#!/usr/bin/env bash
set -Eeuo pipefail

# Builds the MEKE ARM64 GSI product from an AOSP source checkout.
# Usage: scripts/meke/build_aosp_gsi.sh [SOURCE_DIR] [userdebug|user]
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SOURCE_DIR="${1:-$HOME/android/meke-aosp}"
VARIANT="${2:-userdebug}"
JOBS="${BUILD_JOBS:-$(nproc)}"

case "$VARIANT" in
  user|userdebug) ;;
  *) echo "[ERROR] Variant must be user or userdebug." >&2; exit 2 ;;
esac

if [[ ! -d "$SOURCE_DIR/.repo" ]]; then
  echo "[ERROR] No AOSP checkout at $SOURCE_DIR. Run bootstrap_aosp.sh first." >&2
  exit 1
fi

bash "$ROOT/scripts/meke/integrate_aosp.sh" "$SOURCE_DIR"

cd "$SOURCE_DIR"
source build/envsetup.sh
lunch "meke_gsi_arm64-$VARIANT"
m systemimage -j"$JOBS"

IMAGE="$SOURCE_DIR/out/target/product/generic_arm64/system.img"
if [[ ! -s "$IMAGE" ]]; then
  echo "[ERROR] Expected MEKE system image was not produced: $IMAGE" >&2
  exit 1
fi

OUTPUT_DIR="$SOURCE_DIR/meke-out"
OUTPUT="$OUTPUT_DIR/meke-os-gsi-arm64-$VARIANT.img"
mkdir -p "$OUTPUT_DIR"
cp --reflink=auto "$IMAGE" "$OUTPUT"
sha256sum "$OUTPUT" > "$OUTPUT.sha256"

{
  printf 'Product: meke_gsi_arm64\n'
  printf 'Variant: %s\n' "$VARIANT"
  printf 'AOSP manifest lock SHA-256: '
  if [[ -s "$SOURCE_DIR/meke-aosp-manifest-lock.xml" ]]; then
    sha256sum "$SOURCE_DIR/meke-aosp-manifest-lock.xml" | awk '{print $1}'
  else
    printf 'not available\n'
  fi
  printf 'Image SHA-256: '
  sha256sum "$OUTPUT" | awk '{print $1}'
} > "$OUTPUT.build-info.txt"

echo "[OK] MEKE ARM64 GSI image built and checksummed."
echo "[OUTPUT] $OUTPUT"
echo "[CHECKSUM] $OUTPUT.sha256"
echo "[BUILD INFO] $OUTPUT.build-info.txt"
echo "[NOTICE] Hardware compatibility still requires per-device validation."
