import unittest
from notify import alerts, send_telegram

class NotifyTests(unittest.TestCase):
    def test_thresholds(self):
        self.assertEqual(len(alerts({"memory":{"used_percent":95},"root_storage":{"used_percent":90},"thermal_celsius":{"z":81}})),3)
    def test_missing(self):
        self.assertEqual(alerts({"memory":{"used_percent":None},"root_storage":None}),[])
    def test_invalid(self):
        self.assertEqual(alerts({"memory":{"used_percent":True},"thermal_celsius":{"z":float("nan")}}),[])
    def test_invalid_credentials(self):
        with self.assertRaises(ValueError):
            send_telegram("test","invalid","123")
