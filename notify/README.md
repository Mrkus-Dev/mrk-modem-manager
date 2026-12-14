# HealthPing — initial version

One-shot local health check with configurable RAM, root filesystem and temperature thresholds.

```sh
python3 notify/notify.py
python3 notify/notify.py --ram 90 --disk 90 --temp 80
```

Default mode prints a local report only. Optional Telegram delivery is enabled solely by `--send-telegram` and requires an existing authorized bot and destination chat configured locally through `MRK_TELEGRAM_TOKEN` and `MRK_TELEGRAM_CHAT_ID`. Do not post these values in issues or commit them. Only threshold alerts are sent, not host IPs, SMS, credentials, interface names or device identifiers. No automatic schedule or incoming bot commands. Telegram delivery has not been live-tested. A missing reading does not prove a healthy system. Thresholds are configurable screening values, not hardware safety limits. Career alerts remain planned.
