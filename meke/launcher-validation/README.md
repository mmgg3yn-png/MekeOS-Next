# MEKE Home compile validation

This Gradle project compiles the same Java source, manifest, and resources used by the AOSP Soong module. It is a validation harness only; the shipped ROM build still uses the Soong module in the AOSP tree.

It uses JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0, and Gradle 8.13. The CI job installs the SDK packages directly with sdkmanager; it does not use the deprecated standalone `tools` SDK package.

Local command from the repository root:

```bash
gradle -p meke/launcher-validation assembleDebug
```

The APK output is for compile verification and is not a ROM image or a release package.
