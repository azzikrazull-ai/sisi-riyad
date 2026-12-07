"""Menyiapkan assets/index.html untuk APK.

index.html di root repo adalah satu-satunya sumber tampilan. Saat build APK,
file itu disalin lalu diubah sedikit di sini:

1. Chat disimpan lewat jembatan native (SharedPreferences) — localStorage
   pada halaman file:// ditolak di sebagian WebView, dan chat bisa hilang.
2. Tidak ada lagi pemanggilan localStorage yang tidak dijaga.

Pemakaian (dari folder android/):
    python3 tools/patch_assets.py assets/index.html
"""

import pathlib
import sys

HELPER = """<script>
/* Ditambahkan saat build APK: chat disimpan di penyimpanan aplikasi Android,
   karena localStorage pada halaman file:// ditolak di sebagian HP. */
(function () {
  var KEY = "sisi-riyad-v1";
  var memory = null;

  function bridge() {
    var b = window.SisiSms;
    return b && typeof b.readStore === "function" && typeof b.writeStore === "function" ? b : null;
  }

  window.ssRead = function () {
    var b = bridge();
    var saved = null;
    if (b) { try { saved = b.readStore() || null; } catch (e) { saved = null; } }
    if (saved) return saved;
    var web = null;
    try { web = window.localStorage.getItem(KEY); } catch (e) { web = memory; }
    if (web && b) { try { b.writeStore(web); } catch (e) {} }
    return web;
  };

  window.ssWrite = function (value) {
    memory = value;
    var b = bridge();
    if (b) { try { b.writeStore(value); } catch (e) {} }
    try { window.localStorage.setItem(KEY, value); } catch (e) {}
  };
})();
</script>
"""

REPLACEMENTS = [
    ("      var raw = localStorage.getItem(KEY);\n",
     "      var raw = ssRead();\n"),
    ("      localStorage.setItem(KEY, JSON.stringify(state));\n",
     "      ssWrite(JSON.stringify(state));\n"),
    ("  var firstRun = !localStorage.getItem(KEY);\n",
     "  var firstRun = !ssRead();\n"),
]

ANCHOR = "<script>\n(function () {\n  \"use strict\";\n"


def main(path):
    target = pathlib.Path(path)
    html = target.read_text(encoding="utf-8")

    for old, new in REPLACEMENTS:
        found = html.count(old)
        if found != 1:
            raise SystemExit("patch_assets: pola tidak ditemukan sekali (%d): %r" % (found, old.strip()))
        html = html.replace(old, new)

    if html.count(ANCHOR) != 1:
        raise SystemExit("patch_assets: skrip aplikasi tidak ditemukan")
    html = html.replace(ANCHOR, HELPER + ANCHOR, 1)

    if "localStorage.getItem(KEY)" in html.replace(HELPER, ""):
        raise SystemExit("patch_assets: masih ada localStorage yang belum dijaga")

    target.write_text(html, encoding="utf-8")
    print("patched", target, len(html), "byte")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "assets/index.html")
