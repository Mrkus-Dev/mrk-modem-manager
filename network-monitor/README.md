# NodePulse — 0.1.0 experimental

A lightweight, local-only Linux health collector for Armbian and similar Linux systems. No server, Docker, root privilege, external network call or third-party Python package is required. Python 3.8+ recommended. OpenWrt support depends on Python and kernel interfaces and has not been verified.

## Usage
From the checked-out repository:
```sh
python3 network-monitor/monitor.py
python3 network-monitor/monitor.py --compact
```

The JSON report includes uptime, load averages (not CPU utilization percentage), logical CPU count, RAM and swap, root filesystem usage, available thermal-zone readings and cumulative interface RX/TX byte counters (not instantaneous bandwidth). Missing metrics are null or empty. The collector reads /proc and /sys and does not change system settings, storage, swap, modem or network configuration.

## Test
```sh
python3 -m unittest discover -s network-monitor -p 'test_*.py'
```

Synthetic fixtures are used for parser tests. Root filesystem test observes the temporary directory's filesystem. No personal messages, credentials, IP addresses or device identifiers are collected. Interface names are local metadata; review reports before sharing.

## Next
Test on physical Armbian hardware, then design an opt-in local dashboard and sampling/rate calculations. No remote endpoint or Telegram bot is enabled in this version.

The parent repository MIT license applies.

## Dashboard
Run `python3 network-monitor/dashboard.py` and open `http://127.0.0.1:8765` on the same host. For a headless STB, use an authenticated SSH local port forward from your own computer; do not expose the server directly to the internet.

Dashboard now estimates CPU utilization and per-interface transfer rates from consecutive samples. First sample, reset counters and long gaps are unknown, not zero. The CLI retains cumulative counters and load averages. Run `node network-monitor/test_rates.js` for offline delta tests.
