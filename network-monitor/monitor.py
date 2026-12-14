#!/usr/bin/env python3
"""Local read-only Linux health report; standard library only."""
import argparse
import json
import os
import shutil
from pathlib import Path

def read_text(path):
    try:
        return path.read_text(encoding="ascii", errors="replace")
    except OSError:
        return ""

def number(value):
    try:
        n = int(value)
        return n if n >= 0 else None
    except (TypeError, ValueError):
        return None

def memory(text):
    values = {}
    for line in text.splitlines():
        key, sep, rest = line.partition(":")
        parts = rest.split()
        if sep and len(parts) >= 2 and parts[1] == "kB":
            n = number(parts[0])
            if n is not None:
                values[key] = n * 1024
    total = values.get("MemTotal")
    available = values.get("MemAvailable")
    swap = values.get("SwapTotal")
    swap_free = values.get("SwapFree")
    return {
        "total_bytes": total,
        "available_bytes": available,
        "used_percent": round((total - available) * 100 / total, 1)
        if total and available is not None and available <= total else None,
        "swap_total_bytes": swap,
        "swap_free_bytes": swap_free,
    }

def network(text):
    devices = {}
    for line in text.splitlines():
        name, sep, rest = line.partition(":")
        name = name.strip()
        parts = rest.split()
        if sep and name and name != "lo" and len(parts) >= 16:
            rx, tx = number(parts[0]), number(parts[8])
            if rx is not None and tx is not None:
                devices[name] = {"rx_bytes": rx, "tx_bytes": tx}
    return devices

def finite_float(value):
    try:
        n = float(value)
        return n if 0 <= n < float("inf") else None
    except (ValueError, TypeError):
        return None

def cpu_counters(text):
    parts = text.splitlines()[0].split() if text.splitlines() else []
    if not parts or parts[0] != "cpu" or len(parts) < 5:
        return None
    values = [number(x) for x in parts[1:9]]
    if any(x is None for x in values):
        return None
    return {"total": sum(values), "idle": values[3] + (values[4] if len(values) > 4 else 0)}

def collect(proc=Path("/proc"), thermal=Path("/sys/class/thermal"), disk=Path("/")):
    loads = read_text(proc / "loadavg").split()
    uptime = read_text(proc / "uptime").split()
    temps = {}
    for zone in sorted(thermal.glob("thermal_zone*")):
        raw = read_text(zone / "temp").strip()
        try:
            n = int(raw)
            if -40000 <= n <= 200000:
                temps[zone.name] = round(n / 1000, 1)
        except ValueError:
            pass
    try:
        d = shutil.disk_usage(disk)
        storage = {"total_bytes": d.total, "used_bytes": d.used,
                   "free_bytes": d.free, "used_percent": round(d.used * 100 / d.total, 1) if d.total else None}
    except OSError:
        storage = None
    return {
        "schema_version": 1,
        "uptime_seconds": finite_float(uptime[0]) if uptime else None,
        "load_average": [finite_float(x) for x in loads[:3]] if len(loads) >= 3 else None,
        "cpu_count": os.cpu_count(),
        "cpu_counters": cpu_counters(read_text(proc / "stat")),
        "memory": memory(read_text(proc / "meminfo")),
        "root_storage": storage,
        "thermal_celsius": temps,
        "network_counters": network(read_text(proc / "net/dev")),
    }

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compact", action="store_true", help="single-line JSON")
    args = parser.parse_args()
    print(json.dumps(collect(), indent=None if args.compact else 2, allow_nan=False, sort_keys=True))

if __name__ == "__main__":
    main()
