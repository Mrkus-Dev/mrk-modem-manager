# Developer toolkit status

All initial modules are in this monorepo. No new independent repository, production deployment, IPK, store listing or public site is implied.

| Module | Implemented scope | Remaining validation |
| --- | --- | --- |
| Android | v0.3.0 alpha dashboard and official SMS portal | Physical modem and native SMS integration |
| modem-core | Java read-only client and JAR CI | Hardware and other protocols |
| API lab | Synthetic XML regression fixtures | Firmware-specific tests |
| network-monitor | JSON collector, loopback dashboard and sampled CPU/network rates | Physical STB validation |
| luci-modem | Authenticated LuCI read-only system view scaffold | SDK package build, LTE adapter and OpenWrt device tests |
| modem-extension | Chromium active-tab read-only signal endpoint | Browser install and hardware tests |
| notify | One-shot thresholds and opt-in Telegram sender | Live delivery, schedules and career notifications |
| site | Static portfolio and two blog articles | Browser review, hosting |

The source archive includes no private credentials or real SMS. For each module see its README. CI checks source syntax and offline behavior where feasible. A passing CI run does not prove device compatibility or production readiness.
