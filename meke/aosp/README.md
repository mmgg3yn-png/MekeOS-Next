# MEKE AOSP integration

This directory contains the first source-built MEKE product layer.

## What's included

- `device/meke/gsi`: Android ARM64 GSI product inheriting Google's `gsi_arm64` configuration and adding the MEKE package.
- `packages/apps/MekeLauncher`: first-party Android HOME application, built by Soong and installed as `MekeLauncher`.

The upstream generic device configuration remains the board/device baseline. MEKE does not replace vendor, kernel, bootloader, or firmware files.

## Integrate into an AOSP checkout

From the MEKE repository root:

```bash
bash scripts/meke/integrate_aosp.sh /path/to/aosp
cd /path/to/aosp
source build/envsetup.sh
lunch meke_gsi_arm64-userdebug
m systemimage
```

The expected image path is `out/target/product/generic_arm64/system.img`.

## Launcher status

MEKE Home currently provides a clock/date header, app search and launch grid, persistent dark/light themes, and shortcuts into Android Internet, Bluetooth, and Settings screens. It uses Android framework APIs only and does not bundle OEM apps or proprietary resources.

This is the first functional UI module, not a finished desktop experience. More SystemUI, settings, overlay, accessibility, and device validation work is still required.
