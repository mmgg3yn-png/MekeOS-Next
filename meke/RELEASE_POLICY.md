# MEKE OS release policy

A downloadable image may be labelled **MEKE OS** only after all of these are true:

- [ ] The image was built from the recorded AOSP manifest revision.
- [ ] The MEKE product makefile and first-party packages were selected by the build.
- [ ] The MekeLauncher Soong module compiles and is present in the resulting image.
- [ ] The output image exists and its SHA-256 is recorded.
- [ ] Image filesystem and partition metadata are verified.
- [ ] Build logs and source revision are attached to the release.
- [ ] SELinux is enforcing in the release configuration.
- [ ] Boot, reboot, encryption, Wi-Fi, mobile data, audio, camera, sensors, and Bluetooth have been tested on each claimed device.
- [ ] Device-specific installation instructions and recovery path are documented.
- [ ] All included third-party components have compatible redistribution licenses.

A generic GSI is a development artifact. It is not a guarantee of compatibility with every Treble device. Do not publish proprietary OEM binaries or Google applications unless redistribution is explicitly permitted. Never mark an unbuilt or untested image as a release.
