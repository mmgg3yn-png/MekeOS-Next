#!/usr/bin/env bash
set -Eeuo pipefail

# Builds the clean upstream AOSP ARM64 GSI baseline.
# This is NOT a branded MEKE OS release until MEKE product integration is added.
# Usage: scripts/meke/build_aosp_gsi.sh [SOURCE_DIR] [userdebug|user]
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

cd "$SOURCE_DIR"
source build/envsetup.sh
lunch "gsi_arm64-$VARIANT"
m systemimage -j"$JOBS"

IMAGE="$SOURCE_DIR/out/target/product/generic_arm64/system.img"
if [[ ! -s "$IMAGE" ]]; then
  echo "[ERROR] Expected GSI image was not produced: $IMAGE" >&2
  exit 1
fi

mkdir -p "$SOURCE_DIR/meke-out"
cp --reflink=auto "$IMAGE" "$SOURCE_DIR/meke-out/aosp-gsi-arm64-$VARIANT.img"
sha256sum "$SOURCE_DIR/meke-out/aosp-gsi-arm64-$VARIANT.img" \
  > "$SOURCE_DIR/meke-out/aosp-gsi-arm64-$VARIANT.img.sha256"

echo "[OK] AOSP baseline image built and checksummed."
echo "[NOTICE] This is an AOSP baseline, not yet a MEKE OS release."
echo "[OUTPUT] $SOURCE_DIR/meke-out/aosp-gsi-arm64-$VARIANT.img"
