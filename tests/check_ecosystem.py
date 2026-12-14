import json
from html.parser import HTMLParser
from pathlib import Path
import unittest

ROOT=Path(__file__).resolve().parent.parent

class Links(HTMLParser):
    def __init__(self):
        super().__init__()
        self.links=[]
    def handle_starttag(self,tag,attrs):
        for k,v in attrs:
            if k in ("href","src") and v and not v.startswith(("https://","#")):
                self.links.append(v)

class EcosystemTests(unittest.TestCase):
    def test_site_links(self):
        for path in (ROOT/"site").rglob("*.html"):
            parser=Links()
            parser.feed(path.read_text(encoding="utf8"))
            for link in parser.links:
                self.assertTrue((path.parent/link).is_file(),f"{path}: {link}")
    def test_extension_scope(self):
        manifest=json.loads((ROOT/"modem-extension/manifest.json").read_text())
        self.assertEqual(set(manifest["permissions"]),{"activeTab","scripting"})
        self.assertNotIn("host_permissions",manifest)
        self.assertTrue((ROOT/"modem-extension"/manifest["action"]["default_popup"]).is_file())
    def test_luci_acl(self):
        acl=json.loads((ROOT/"luci-modem/root/usr/share/rpcd/acl.d/luci-app-mrk-modem.json").read_text())["luci-app-mrk-modem"]
        self.assertNotIn("write",acl)
        self.assertEqual(acl["read"]["ubus"],{"system":["info"]})
if __name__=="__main__":
    unittest.main()
