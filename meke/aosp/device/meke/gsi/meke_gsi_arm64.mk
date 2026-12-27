# Copyright (C) 2026 MEKE OS
# Licensed under the Apache License, Version 2.0.

# Start from Google's generic ARM64 GSI product and add only first-party MEKE
# packages. Keep the generic device/board configuration upstream-owned.
$(call inherit-product, device/generic/common/gsi_arm64.mk)

PRODUCT_NAME := meke_gsi_arm64
PRODUCT_DEVICE := generic_arm64
PRODUCT_BRAND := MEKE
PRODUCT_MODEL := MEKE OS GSI

PRODUCT_PACKAGES += \
    MekeLauncher
