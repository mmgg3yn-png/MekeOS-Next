# MEKE OS engineering workspace

This directory contains MEKE-specific project metadata and future product integration. The existing Android 16 TrebleDroid/ROG5 build solution at the repository root is preserved and is not silently repurposed.

## Current status

- AOSP-first Android 17 development track: planned and isolated on branch `meke-os-aosp17`.
- Generic ARM64 AOSP baseline build scripts: added under `scripts/meke/`.
- MEKE product makefiles, applications, overlays, and a bootable branded image: not yet implemented.
- No installable ZIP or IMG is available at this stage.

## Planned source layout

```text
meke/
  config/          # product defaults and feature flags
  device/gsi/      # MEKE GSI product integration (after upstream target audit)
  overlays/        # legal, first-party RRO resources
  apps/            # first-party MEKE Android applications
  docs/            # engineering notes and release policy
```

The generic AOSP baseline is intentionally built before introducing custom product files. This separates upstream build failures from MEKE integration failures.
