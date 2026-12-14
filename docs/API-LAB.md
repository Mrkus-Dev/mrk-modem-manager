# MRK Modem API Lab — Phase 1

Offline regression fixtures are now part of the Android repository, alongside the reusable `modem-core` Gradle module. Run `bash tests/run.sh` with Java 17. Fixtures are synthetic and contain no actual modem identifiers, credentials or SMS.

| Fixture | Purpose |
| --- | --- |
| signal.xml | Signal field parsing |
| status.xml | Status and client count |
| traffic.xml | Traffic rates |
| partial.xml | Missing fields remain unknown |
| login-required.xml | Reject API error as valid data |

## Physical compatibility matrix
| Device | Signal | Traffic | Official SMS panel |
| --- | --- | --- | --- |
| Orbit Star 2 | Not tested | Not tested | Not tested |
| Huawei HiLink | Not tested | Not tested | Not tested |
| Other modem | Not tested | Not tested | Firmware dependent |

Record only model, firmware version (if available), endpoint availability and test outcome. Never attach SMS content, IMEI, IMSI, credentials or tokens to public issues. Test only your own or authorized modem. Do not bypass authentication or firmware restrictions.

Next: validate the extracted reusable Java client on physical hardware before publishing it separately. Add a documented cross-platform data contract before implementing non-Java adapters. Reference: https://github.com/alrescha79-cmd/bruno-huawei-lte-api.
