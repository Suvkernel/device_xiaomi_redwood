#
# Copyright (C) 2025 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# userdebug builds are for chasing bugs: keep them debuggable, with root ADB
# and no ADB authorization, so a boot that never finishes can still be read
# with adb logcat. Lineage turns debugging off in userdebug otherwise.
ifeq ($(TARGET_BUILD_VARIANT),userdebug)
WITH_ADB_INSECURE := true
endif

# Inherit from redwood device
$(call inherit-product, device/xiaomi/redwood/device.mk)

# Inherit some common Evolution X stuff
$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

PRODUCT_BRAND := POCO
PRODUCT_DEVICE := redwood
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_MODEL := 22101320G
PRODUCT_NAME := lineage_redwood

PRODUCT_GMS_CLIENTID_BASE := android-xiaomi

PRODUCT_SYSTEM_NAME := redwood_global
PRODUCT_SYSTEM_DEVICE := redwood

# A local build otherwise names the account and machine it was built on
PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="redwood_global-user 14 UKQ1.240624.001 OS2.0.17.0.UMSMIXM release-keys" \
    BuildFingerprint=POCO/redwood_global/redwood:14/UKQ1.240624.001/OS2.0.17.0.UMSMIXM:user/release-keys \
    BuildHostname=android-build \
    BuildUsername=builder \
    DeviceName=$(PRODUCT_SYSTEM_DEVICE) \
    DeviceProduct=$(PRODUCT_SYSTEM_NAME)

# Flags
TARGET_INCLUDES_OEM_App := true
TARGET_INCLUDES_DolbyVision := true

# Evolution X
# Official builds need vendor/evolution-priv keys; ours are Unofficial.
# The maintainer shown in the Updater comes from the OTA json, not from here.
EVO_BUILD_TYPE := Unofficial

# Full Google apps, with the Pixel SystemUI and Settings
WITH_GMS := true
TARGET_USES_MINI_GAPPS := false
TARGET_USES_PICO_GAPPS := false

# Side mounted fingerprint, no Quick Tap sensors
TARGET_HAS_UDFPS := false
TARGET_SUPPORTS_QUICK_TAP := false

# Software face unlock (no face HAL on redwood)
TARGET_FACE_UNLOCK_SUPPORTED := true

# Blur stays on, the props in vendor.prop already expect it
TARGET_ENABLE_BLUR := true

# Some packages the tree lists (vendor blobs, Dolby) are not in every build
TARGET_DISABLE_EPPE := true
