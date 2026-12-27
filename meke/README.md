# MEKE OS engineering workspace

This branch keeps the original Android 16 TrebleDroid/ROG5 solution at the repository root untouched and develops MEKE as a separate AOSP-based Android 17 ARM64 GSI product.

## Current implementation

- AOSP source bootstrap and pinned manifest snapshot.
- A dedicated product target: `meke_gsi_arm64-userdebug` / `meke_gsi_arm64-user`.
- A first-party Soong Android application named `MekeLauncher`, registered as a HOME activity and included by the MEKE product.
- A staging script that copies only MEKE-owned product and app files into an AOSP checkout.
- CI validation for shell syntax, XML resources, launcher intent filters, and product integration.

## Not yet completed

- No full AOSP build has been run from this conversation.
- No installable IMG or ZIP has been produced or tested.
- The launcher is the first functional UI module; custom SystemUI, full Settings experience, theme overlays, and advanced cross-device features remain future work.
- Redmi Note 15 4G (spinel) is a later device target, not yet a validated target.

## Source layout

```text
meke/
  aosp/
    device/meke/gsi/                 # MEKE ARM64 GSI product
    packages/apps/MekeLauncher/      # First-party HOME app
  RELEASE_POLICY.md
```

See `meke/aosp/README.md` for local integration and build commands. No proprietary OEM APKs, frameworks, fonts, or firmware are bundled.
