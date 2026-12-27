# MEKE OS — Architecture and Engineering Plan

**Project:** MEKE OS  
**Track:** AOSP-based, generic-first Android platform  
**Initial target:** ARM64 GSI  
**Development branch:** `meke-os-aosp17`  
**Status:** Foundation and build infrastructure; no installable MEKE image has been produced yet.

## Product principles

1. AOSP is the upstream platform. OEM interfaces are design references, not binary/framework sources to merge.
2. Keep the generic system independent from device-specific vendor, kernel, firmware, and proprietary components.
3. Prefer public Android APIs, Runtime Resource Overlays (RRO), Launcher APIs, and separately testable apps before modifying framework internals.
4. Keep every imported component license-compliant. Do not redistribute proprietary OEM APKs, fonts, icons, animations, or firmware without permission.
5. Never publish an image as installable until its build provenance, SHA-256, image structure, and device compatibility have been verified.

## Architecture layers

- **AOSP platform:** framework, system services, Package Manager, permissions, SELinux, ART, and platform build.
- **MEKE product layer:** product makefiles, properties, default packages, overlays, permissions, and resource configuration.
- **MEKE experience apps:** Launcher, Settings companion, Theme Manager, Gallery, and optional assistant.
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

## Release stages

- **Foundation:** reproducible AOSP source sync, pinned manifest, build scripts, CI checks.
- **Alpha 0:** unmodified upstream GSI baseline builds and passes image checks.
- **Alpha 1:** MEKE product branding, default configuration, and first-party launcher.
- **Alpha 2:** theme manager, RRO overlays, lock-screen and SystemUI work.
- **Alpha 3:** optional assistant and advanced integrations.
- **Device beta:** per-device vendor/kernel compatibility and hardware testing.
- **Stable:** release only after CTS/VTS scope, SELinux, encryption, radio, camera, audio, and OTA checks are documented.

## Build baseline

The initial pipeline follows Google's current AOSP guidance:
- manifest branch: `android-latest-release` (resolved and recorded at sync time)
- initial generic target: `gsi_arm64-userdebug`
- build output: `out/target/product/generic_arm64/system.img`

The first build is an upstream AOSP baseline, not yet a MEKE-branded ROM. Product integration must be implemented and validated before calling any artifact a MEKE OS release.

## Build capacity

AOSP builds require a dedicated Linux x86_64 environment with substantial RAM and disk. GitHub-hosted runners are not assumed to have enough capacity. The full build workflow therefore targets an explicitly configured self-hosted runner labelled `meke-builder`; ordinary GitHub-hosted CI only validates repository scripts and metadata.

## Safety

Do not flash a generic image merely because it builds. GSI compatibility depends on device Treble support, architecture, partition layout, VNDK level, vendor implementation, bootloader state, and device-specific limitations. The Redmi Note 15 4G (spinel) remains a later device target and must be validated independently.
