# MRK Modem Core — v0.1.0 experimental

A reusable Java 8-compatible library extracted from MRK Modem Manager. It is currently a Gradle subproject, not a separate GitHub repository or published Maven package. It has no Android dependencies.

## Build
From the parent project, use Gradle 8.11.1 and JDK 17:
```sh
gradle :modem-core:jar
bash tests/run.sh
```
CI uploads the library JAR and the Android debug APK separately after successful builds.

## Example
```java
import id.mrkx.modemmanager.ModemClient;
ModemClient.Snapshot demo = ModemClient.demo();
System.out.println(demo.value("rsrp"));
```

For your own authorized modem only, `ModemClient.read(localIpv4)` performs three fixed read-only HiLink requests. It returns a snapshot with available values and errors; missing fields are unknown. In an Android app call on a worker thread, not the main UI thread.

## Constraints
Private IPv4 only, no redirects or proxies, response size limit, XML declaration restrictions, no credentials, no SMS access, no automatic discovery, no write commands. Legacy HTTP is unencrypted; use only on a trusted local network. Physical modem compatibility remains unverified. This Java module is not directly usable by browser extensions or LuCI; those integrations require platform-specific adapters implementing a documented data contract.

The parent repository MIT license applies. Package name retained for compatibility with the Android app.
