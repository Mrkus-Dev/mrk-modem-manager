#!/usr/bin/env python3
"""Loopback-only MRK health dashboard; no remote access or external dependencies."""
import argparse
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from monitor import collect

ROOT = Path(__file__).resolve().parent
STATIC = {"/": ("dashboard.html", "text/html; charset=utf-8"),
          "/dashboard.js": ("dashboard.js", "application/javascript; charset=utf-8"),
          "/rates.js": ("rates.js", "application/javascript; charset=utf-8"),
          "/dashboard.css": ("dashboard.css", "text/css; charset=utf-8")}

class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.headers.get("Host") not in ("127.0.0.1:"+str(self.server.server_port), "localhost:"+str(self.server.server_port)):
            self.send_error(403)
            return
        if self.path == "/api/health":
            body = json.dumps(collect(), allow_nan=False).encode()
            mime = "application/json"
        elif self.path in STATIC:
            file, mime = STATIC[self.path]
            body = (ROOT / file).read_bytes()
        else:
            self.send_error(404)
            return
        self.send_response(200)
        self.send_header("Content-Type", mime)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("X-Frame-Options", "DENY")
        self.send_header("Content-Security-Policy", "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'")
        self.end_headers()
        self.wfile.write(body)

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--port", type=int, default=8765)
    a = p.parse_args()
    if not 1024 <= a.port <= 65535:
        p.error("port must be 1024-65535")
    with ThreadingHTTPServer(("127.0.0.1", a.port), Handler) as server:
        print("NodePulse dashboard: http://127.0.0.1:"+str(a.port), flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass

if __name__ == "__main__":
    main()
