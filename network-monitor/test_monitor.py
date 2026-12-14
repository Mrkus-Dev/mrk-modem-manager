import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from monitor import memory, network, collect, cpu_counters

class MonitorTests(unittest.TestCase):
    def test_cpu_counters(self):
        self.assertEqual(cpu_counters("cpu 10 2 5 20 3 1 1 0 5 0"), {"total":42,"idle":23})
        self.assertIsNone(cpu_counters("invalid"))

    def test_memory(self):
        m = memory("MemTotal: 2048 kB\nMemAvailable: 512 kB\nSwapTotal: 1024 kB\nSwapFree: 768 kB")
        self.assertEqual(m["used_percent"], 75.0)
        self.assertEqual(m["swap_free_bytes"], 786432)

    def test_missing(self):
        self.assertIsNone(memory("")["used_percent"])
        self.assertIsNone(memory("MemTotal: 100 kB\nMemAvailable: 200 kB")["used_percent"])

    def test_network(self):
        counters = network("eth0: 100 1 0 0 0 0 0 0 200 1 0 0 0 0 0 0\nlo: 1 0 0 0 0 0 0 0 2 0 0 0 0 0 0 0\nbad: 1")
        self.assertEqual(counters, {"eth0": {"rx_bytes": 100, "tx_bytes": 200}})

    def test_collect(self):
        with TemporaryDirectory() as root:
            p = Path(root)
            (p / "net").mkdir()
            (p / "uptime").write_text("123.5 10.0")
            (p / "loadavg").write_text("0.1 0.2 0.3 1/100 12")
            (p / "meminfo").write_text("MemTotal: 1024 kB\nMemAvailable: 512 kB")
            (p / "net/dev").write_text("eth0: 100 1 0 0 0 0 0 0 200 1 0 0 0 0 0 0")
            (p / "thermal_zone0").mkdir()
            (p / "thermal_zone0/temp").write_text("47000")
            data = collect(p, p, p)
            self.assertEqual(data["uptime_seconds"], 123.5)
            self.assertEqual(data["thermal_celsius"], {"thermal_zone0": 47.0})
            self.assertEqual(data["memory"]["used_percent"], 50.0)
            self.assertEqual(data["load_average"], [0.1, 0.2, 0.3])
            self.assertEqual(data["network_counters"]["eth0"]["tx_bytes"], 200)
            self.assertIsNotNone(data["root_storage"])

    def test_invalid_load(self):
        with TemporaryDirectory() as root:
            p = Path(root)
            (p / "loadavg").write_text("NaN -1 inf")
            self.assertEqual(collect(p, p, p)["load_average"], [None, None, None])

if __name__ == "__main__":
    unittest.main()
