#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

bash -n "$ROOT/scripts/meke/bootstrap_aosp.sh"
bash -n "$ROOT/scripts/meke/build_aosp_gsi.sh"
bash -n "$ROOT/scripts/meke/integrate_aosp.sh"

python3 - "$ROOT" <<'PY'
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

root = Path(sys.argv[1])
required = [
    "MEKE_OS_ARCHITECTURE.md",
    "meke/README.md",
    "meke/RELEASE_POLICY.md",
    "meke/aosp/README.md",
    "meke/aosp/device/meke/gsi/AndroidProducts.mk",
    "meke/aosp/device/meke/gsi/meke_gsi_arm64.mk",
    "meke/aosp/packages/apps/MekeLauncher/Android.bp",
    "meke/aosp/packages/apps/MekeLauncher/AndroidManifest.xml",
    "meke/aosp/packages/apps/MekeLauncher/src/org/meke/launcher/MainActivity.java",
    "scripts/meke/bootstrap_aosp.sh",
    "scripts/meke/build_aosp_gsi.sh",
    "scripts/meke/integrate_aosp.sh",
]
missing = [item for item in required if not (root / item).is_file()]
if missing:
    raise SystemExit("Missing required project files: " + ", ".join(missing))

xml_files = [
    root / "meke/aosp/packages/apps/MekeLauncher/AndroidManifest.xml",
    root / "meke/aosp/packages/apps/MekeLauncher/res/values/strings.xml",
    root / "meke/aosp/packages/apps/MekeLauncher/res/values/styles.xml",
    root / "meke/aosp/packages/apps/MekeLauncher/res/drawable/ic_meke_launcher.xml",
]
for path in xml_files:
    ET.parse(path)

manifest = ET.parse(xml_files[0]).getroot()
android_ns = "{http://schemas.android.com/apk/res/android}"
activities = manifest.findall("./application/activity")
if not activities:
    raise SystemExit("MEKE Home has no activity")
home_categories = {
    node.attrib.get(android_ns + "name")
    for node in activities[0].findall("./intent-filter/category")
}
if "android.intent.category.HOME" not in home_categories:
    raise SystemExit("MEKE Home is missing the HOME intent category")

product = (root / "meke/aosp/device/meke/gsi/meke_gsi_arm64.mk").read_text()
if "inherit-product, device/generic/common/gsi_arm64.mk" not in product:
    raise SystemExit("MEKE GSI must inherit the upstream generic ARM64 GSI product")
if "MekeLauncher" not in product:
    raise SystemExit("MEKE product does not include MekeLauncher")

launcher = (root / "meke/aosp/packages/apps/MekeLauncher/src/org/meke/launcher/MainActivity.java").read_text()
for feature in ("CATEGORY_LAUNCHER", "ACTION_INTERNET_CONNECTIVITY", "dark_theme"):
    if feature not in launcher:
        raise SystemExit(f"MEKE Home source is missing expected feature marker: {feature}")

print("MEKE product, launcher manifest/resources, and source checks: OK")
PY

echo "[OK] MEKE shell syntax and repository checks passed."
