# MEKE OS engineering workspace

This branch keeps the original Android 16 TrebleDroid/ROG5 solution at the repository root untouched and develops MEKE as a separate AOSP-based Android 17 ARM64 GSI product.

## Current implementation

- AOSP source bootstrap and pinned manifest snapshot.
- Dedicated `meke_gsi_arm64-userdebug` / `meke_gsi_arm64-user` product target.
- First-party Soong Android HOME app named `MekeLauncher`, included by the MEKE product.
- Generic `Launcher3QuickStep` removed from this product so MEKE Home is the single HOME provider.
- Product identity properties for MEKE OS 0.1.0-alpha.1.
- Staging/build scripts plus CI validation for shell syntax, XML resources, app source and Gradle compilation.

## Not yet completed

- The launcher compile is being checked by GitHub Actions; its run must finish successfully before we call it compile-verified.
- No full AOSP system image has been built from this branch yet.
- No installable IMG or ZIP has been tested.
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
