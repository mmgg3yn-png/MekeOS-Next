# MEKE Home compile validation

This small Gradle project compiles the same Java source, manifest, and resources used by the AOSP Soong module. It is a validation harness only; the shipped ROM build still uses the Soong module in the AOSP tree.

Local command from the repository root:

```bash
gradle -p meke/launcher-validation assembleDebug
```

The APK output is for compile verification and is not a ROM image or a release package.
