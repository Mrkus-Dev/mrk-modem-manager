#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac -d "$OUT" app/src/main/java/id/mrkx/modemmanager/ModemClient.java tests/ClientTest.java
java -cp "$OUT" id.mrkx.modemmanager.ClientTest
