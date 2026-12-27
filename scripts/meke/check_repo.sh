#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

bash -n "$ROOT/scripts/meke/bootstrap_aosp.sh"
bash -n "$ROOT/scripts/meke/build_aosp_gsi.sh"

python3 - "$ROOT" <<'PY'
from pathlib import Path
import sys
root = Path(sys.argv[1])
required = [
    "MEKE_OS_ARCHITECTURE.md",
    "meke/README.md",
    "meke/RELEASE_POLICY.md",
    "scripts/meke/bootstrap_aosp.sh",
    "scripts/meke/build_aosp_gsi.sh",
]
missing = [p for p in required if not (root / p).is_file()]
if missing:
    raise SystemExit("Missing required project files: " + ", ".join(missing))
print("MEKE repository structure: OK")
PY
echo "[OK] Shell syntax and repository structure checks passed."
