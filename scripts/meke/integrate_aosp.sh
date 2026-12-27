#!/usr/bin/env bash
set -Eeuo pipefail

# Copy the MEKE product and first-party launcher into a clean AOSP checkout.
# Usage: bash scripts/meke/integrate_aosp.sh [AOSP_SOURCE_DIR]
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SOURCE_DIR="${1:-$HOME/android/meke-aosp}"

if [[ ! -d "$SOURCE_DIR/.repo" ]]; then
  echo "[ERROR] No AOSP checkout at $SOURCE_DIR. Run bootstrap_aosp.sh first." >&2
  exit 1
fi

PRODUCT_SOURCE="$ROOT/meke/aosp/device/meke/gsi"
LAUNCHER_SOURCE="$ROOT/meke/aosp/packages/apps/MekeLauncher"
PRODUCT_DEST="$SOURCE_DIR/device/meke/gsi"
LAUNCHER_DEST="$SOURCE_DIR/packages/apps/MekeLauncher"

for required in "$PRODUCT_SOURCE/AndroidProducts.mk" \
                "$PRODUCT_SOURCE/meke_gsi_arm64.mk" \
                "$LAUNCHER_SOURCE/Android.bp" \
                "$LAUNCHER_SOURCE/AndroidManifest.xml" \
                "$LAUNCHER_SOURCE/src/org/meke/launcher/MainActivity.java"; do
  if [[ ! -s "$required" ]]; then
    echo "[ERROR] Missing MEKE integration file: $required" >&2
    exit 1
  fi
done

mkdir -p "$PRODUCT_DEST" "$LAUNCHER_DEST"
cp -a "$PRODUCT_SOURCE/." "$PRODUCT_DEST/"
cp -a "$LAUNCHER_SOURCE/." "$LAUNCHER_DEST/"

echo "[OK] MEKE product staged at $PRODUCT_DEST"
echo "[OK] MEKE Home module staged at $LAUNCHER_DEST"
echo "[NEXT] Build with: lunch meke_gsi_arm64-userdebug && m systemimage"
