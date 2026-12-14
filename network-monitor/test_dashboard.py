import http.client
import threading
import unittest
from http.server import ThreadingHTTPServer
from dashboard import Handler

class DashboardTests(unittest.TestCase):
    def test_http(self):
        server=ThreadingHTTPServer(("127.0.0.1",0),Handler)
        thread=threading.Thread(target=server.serve_forever,daemon=True)
        thread.start()
        try:
            for path,host,status in [("/",None,200),("/api/health",None,200),("/dashboard.js",None,200),("/../README.md",None,404),("/","example.invalid",403)]:
                conn=http.client.HTTPConnection("127.0.0.1",server.server_port,timeout=3)
                conn.request("GET",path,headers={"Host":host} if host else {})
                res=conn.getresponse()
                self.assertEqual(res.status,status)
                data=res.read()
                if path=="/api/health" and status==200:
                    self.assertIn(b'"schema_version": 1',data)
                conn.close()
        finally:
            server.shutdown()
            server.server_close()
            thread.join(3)
