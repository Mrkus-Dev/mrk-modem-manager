# MRK LuCI Modem — initial integration scaffold

A read-only LuCI system status view using the existing authenticated OpenWrt RPC session. No root shell commands, new remote service, modem credentials, or configuration changes. Current view shows router uptime, load and RAM, **not LTE signal or SMS yet**.

Build using a matching OpenWrt source tree and its LuCI feed: place this directory under the feed's applications/luci-app-mrk-modem, then select/build the package using the normal OpenWrt SDK process. Package layout and JavaScript are checked in CI, but no actual IPK build or device installation has been verified. Do not install on a production router before matching-version tests. Future modem adapter will use a documented read-only interface and explicitly authorized device access.
