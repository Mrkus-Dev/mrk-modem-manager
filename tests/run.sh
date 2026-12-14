#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac -d "$OUT" modem-core/src/main/java/id/mrkx/modemmanager/ModemClient.java app/src/main/java/id/mrkx/modemmanager/PortalOrigin.java tests/ClientTest.java tests/PortalOriginTest.java tests/FixtureTest.java
java -cp "$OUT" id.mrkx.modemmanager.ClientTest
java -cp "$OUT" id.mrkx.modemmanager.PortalOriginTest
java -cp "$OUT" id.mrkx.modemmanager.FixtureTest
