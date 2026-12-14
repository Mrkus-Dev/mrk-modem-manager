# MRK Modem Manager
Independent Android network monitoring project by MRKX. Inspired by [Huawei Manager Mobile](https://github.com/alrescha79-cmd/huawei-manager-mobile). No affiliation with Huawei or upstream developer.

## v0.1.0 experimental
- Read-only signal, connection and traffic monitoring on an authorized local modem.
- Offline demo, foreground polling, per-session history and CSV sharing.
- Android 7+; Java 17, Android SDK 35; no third-party runtime libraries.
- No credentials, advertising or cloud telemetry.

## Build
Open Actions > Android build, then download the debug APK artifact after a successful build. Debug APKs are for testing, not production distribution. To build locally use Gradle 8.11.1 and Android SDK 35: gradle :app:assembleDebug.
Run core tests using bash tests/run.sh.

## Limitations
Only private IPv4 addresses and firmware exposing read-only HiLink endpoints are supported. Authentication-required devices are not yet supported. Legacy HTTP is unencrypted; use your trusted local network. Demo readings are simulated. Physical device compatibility and production release signing are not yet verified.
See docs/ROADMAP.md and SECURITY.md.
