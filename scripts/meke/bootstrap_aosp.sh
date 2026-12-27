#!/usr/bin/env bash
set -Eeuo pipefail

# Initialize/sync a clean AOSP checkout for MEKE OS development.
# Usage: scripts/meke/bootstrap_aosp.sh [SOURCE_DIR]
SOURCE_DIR="${1:-$HOME/android/meke-aosp}"
MANIFEST_BRANCH="${AOSP_MANIFEST_BRANCH:-android-latest-release}"

if ! command -v repo >/dev/null 2>&1; then
  echo "[ERROR] The Android repo launcher is missing. Install Google's repo tool first." >&2
  exit 1
fi
if ! command -v git >/dev/null 2>&1; then
  echo "[ERROR] git is required." >&2
  exit 1
fi

mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"

if [[ ! -d .repo ]]; then
  repo init --partial-clone -u https://android.googlesource.com/platform/manifest -b "$MANIFEST_BRANCH"
else
  echo "[INFO] Existing repo checkout found; keeping its manifest configuration."
fi

repo sync -c --no-tags --optimized-fetch --prune -j"${REPO_JOBS:-8}"
repo manifest -r -o meke-aosp-manifest-lock.xml

echo "[OK] AOSP source synced."
echo "[INFO] Source: $SOURCE_DIR"
echo "[INFO] Manifest: $SOURCE_DIR/meke-aosp-manifest-lock.xml"
