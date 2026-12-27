# MEKE OS — Architecture and Engineering Plan

**Project:** MEKE OS  
**Track:** AOSP-based, generic-first Android platform  
**Initial target:** ARM64 GSI  
**Development branch:** `meke-os-aosp17`  
**Status:** Custom GSI product and first-party HOME app committed; static CI and Gradle app compilation pass; full image build and device validation are pending.

## Product principles

1. AOSP is the upstream platform. OEM interfaces are design references, not binary/framework sources to merge.
2. Keep the generic system independent from device-specific vendor, kernel, firmware, and proprietary components.
3. Prefer public Android APIs, Runtime Resource Overlays (RRO), Launcher APIs, and separately testable apps before modifying framework internals.
4. Keep every imported component license-compliant. Do not redistribute proprietary OEM APKs, fonts, icons, animations, or firmware without permission.
5. Never publish an image as installable until its build provenance, SHA-256, image structure, and device compatibility have been verified.

## Architecture layers

- **AOSP platform:** framework, system services, Package Manager, permissions, SELinux, ART, and platform build.
- **MEKE product layer:** product makefile, MEKE identity properties, package selection, overlays, permissions, and resource configuration.
- **MEKE experience apps:** first-party launcher is implemented as a Soong Android app and added to the GSI product; Theme Manager, Settings companion, Gallery, and optional assistant remain future modules.
- **SystemUI integration:** staged separately; only framework-level changes with a clear need are accepted.
- **GSI compatibility:** Treble/VNDK compatibility and generic ARM64 product configuration.
- **Device editions:** device tree, kernel, vendor interface, proprietary blobs, VINTF, and device-specific validation maintained separately from the generic image.

## Feature inspiration map

| Inspiration | MEKE implementation direction |
|---|---|
| OriginOS | interactive widgets, workspace concepts, motion language |
| ColorOS / realme UI | coherent themes, visual depth, smooth transitions |
| HyperOS | cross-device concepts and multitasking |
| One UI | discoverable customization controls |
| Flyme | contextual assistant workflows |
| Evolution X / crDroid | user-facing customization options |
| Pixel UI | dynamic color and clean baseline |

No proprietary framework or application is copied by default.

## Implemented first UI module

**MEKE Home** is a native Android HOME application built with Soong and included in the custom GSI product. It currently has:

- Live clock and localized date.
- Installed-app discovery, search and launch grid.
- Persistent dark/light appearance switch.
- Shortcuts to Android Internet, Bluetooth and Settings screens.
- First-party vector launcher icon.

MEKE Home declares a higher-priority HOME intent filter. The upstream `Launcher3QuickStep` package is retained because it contains AOSP Quickstep integration used by overview/recents and navigation gestures. The intent priority is a selection hint, not proof of first-boot role assignment; this must be checked on an emulator/device.

A Gradle validation harness compiles the same app source, manifest and resources. GitHub Actions successfully compiled the app and uploaded a validation APK. The ROM build itself uses Soong.

## Release stages

- **Foundation:** reproducible AOSP source sync, pinned manifest, build scripts and CI checks.
- **Alpha 0:** compile MEKE Home, build and inspect the integrated ARM64 GSI image, and validate first-boot HOME/recents behavior.
- **Alpha 1:** product branding, launcher polish and complete app drawer experience.
- **Alpha 2:** theme manager, RRO overlays, lock-screen and SystemUI work.
- **Alpha 3:** optional assistant and advanced integrations.
- **Device beta:** per-device vendor/kernel compatibility and hardware testing.
- **Stable:** release only after CTS/VTS scope, SELinux, encryption, radio, camera, audio and OTA checks are documented.

## Build baseline

The pipeline follows Google's AOSP GSI product structure:
- Manifest branch: `android-latest-release` (resolved and recorded at sync time).
- Upstream base product: `device/generic/common/gsi_arm64.mk`.
- MEKE product: `meke_gsi_arm64`, adding `MekeLauncher` and setting MEKE identity properties.
- Build command: `lunch meke_gsi_arm64-userdebug && m systemimage`.
- Output: `out/target/product/generic_arm64/system.img`.

The resulting image is a MEKE product build only after a successful product build and package-presence check. No full build has been recorded yet.

## Build capacity

AOSP builds require a dedicated Linux x86_64 environment with substantial RAM and disk. GitHub-hosted runners are not assumed to have enough capacity. The full build workflow targets a self-hosted runner labelled `meke-builder`; its availability is not assumed.

## Safety

Do not flash a generic image merely because it builds. GSI compatibility depends on device Treble support, architecture, partition layout, VNDK level, vendor implementation, bootloader state and device-specific limitations. Redmi Note 15 4G (spinel) remains a later device target and must be validated independently.
