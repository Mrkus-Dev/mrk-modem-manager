# SignalDesk (formerly MRK Modem Manager)
Independent Android network monitoring project by MRKX. Inspired by [Huawei Manager Mobile](https://github.com/alrescha79-cmd/huawei-manager-mobile). No affiliation with Huawei or upstream developer.

## v0.3.0 experimental
- Read-only signal, connection and traffic monitoring on an authorized local modem.
- Offline demo, foreground polling, per-session history and CSV sharing.
- Up to 20 saved local modem addresses, per-source RSRP chart, and custom launcher icon. Profiles store only addresses; no credentials.
- Android 7+; Java 17, Android SDK 35; no third-party runtime libraries.
- In-app official modem admin portal with manual login for supported SMS inboxes.
- About developer: Kusnadi Ya (MRKX / MrkusDevv), GitHub Mrkus-Dev.
- No app-managed credentials, SMS export, advertising or cloud telemetry.

## Build
Open Actions > Android build, then download the debug APK artifact after a successful build. Debug APKs are for testing, not production distribution. To build locally use Gradle 8.11.1 and Android SDK 35: gradle :app:assembleDebug.
Run core tests using bash tests/run.sh.

## Reusable modem library
The [modem-core](./modem-core/) Java module contains the shared read-only modem client. CI builds a standalone JAR alongside the Android APK. See [API Lab](./docs/API-LAB.md) for offline regression fixtures and the hardware test matrix.

## Linux network monitor
The [network-monitor](./network-monitor/) experimental Python collector reports local Linux health as JSON without external dependencies or a server. It is a separate module; physical Armbian and OpenWrt compatibility remains untested.

## MRKX ecosystem modules
| Module | Source |
| --- | --- |
| Local health dashboard | [network-monitor](./network-monitor/) |
| LuCI status scaffold | [luci-modem](./luci-modem/) |
| Chromium viewer | [modem-extension](./modem-extension/) |
| Opt-in health alerts | [notify](./notify/) |
| Developer portfolio and blog | [site](./site/) |

See [ecosystem status and limitations](./docs/ECOSYSTEM.md) and [changelog](./CHANGELOG.md). These experimental modules are not separate repositories or production releases.

## Limitations
Only private IPv4 addresses and firmware exposing read-only HiLink endpoints are supported. Native monitoring does not support authentication-required devices yet. The embedded admin portal can be used to log in manually and open the modem's own SMS interface if present. It is not a native SMS inbox, cannot read every modem/SIM, and does not bypass carrier firmware restrictions. Some panels require an external browser or unsupported resources. Legacy HTTP is unencrypted; use your trusted local network. Demo readings are simulated. Physical device compatibility and production release signing are not yet verified.
See docs/ROADMAP.md and SECURITY.md.
