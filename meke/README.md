# MEKE OS engineering workspace

This branch keeps the original Android 16 TrebleDroid/ROG5 solution at the repository root untouched and develops MEKE as a separate AOSP-based Android 17 ARM64 GSI product.

## Current implementation

- AOSP source bootstrap and pinned manifest snapshot.
- Dedicated `meke_gsi_arm64-userdebug` / `meke_gsi_arm64-user` product target.
- First-party Soong Android HOME app named `MekeLauncher`, included by the MEKE product.
- MEKE Home has a higher-priority HOME intent filter; AOSP `Launcher3QuickStep` remains installed for gesture navigation and recents integration.
- Product identity properties for MEKE OS 0.1.0-alpha.1.
- Staging/build scripts, static CI checks, and a passing Gradle Android compile job that uploads a validation APK.

## Not yet completed

- No full AOSP system image has been built from this branch yet.
- No installable IMG or ZIP has been tested.
- Actual first-boot HOME role selection, Quickstep/recents behavior, and navigation gestures still require emulator/device validation.
- Custom SystemUI, full Settings experience, RRO theme overlays, and advanced cross-device features remain future work.
- Redmi Note 15 4G (spinel) is a later device target, not yet validated.

## Source layout

```text
meke/
  aosp/
    device/meke/gsi/                 # MEKE ARM64 GSI product
    packages/apps/MekeLauncher/      # First-party HOME app
  launcher-validation/              # Gradle compile check of the same app sources
  RELEASE_POLICY.md
```

See `meke/aosp/README.md` for local integration and build commands. No proprietary OEM APKs, frameworks, fonts, or firmware are bundled.
