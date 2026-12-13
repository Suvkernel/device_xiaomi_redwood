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

# Inherit some common PixelOS stuff
$(call inherit-product, vendor/custom/config/common_full_phone.mk)

PRODUCT_BRAND := POCO
PRODUCT_DEVICE := redwood
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_MODEL := 22101320G
PRODUCT_NAME := custom_redwood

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

# PixelOS
TARGET_SCREEN_HEIGHT := 2400
TARGET_SCREEN_WIDTH := 1080

# Updater: PixelOS only ships it, with the build type it needs, on official
# builds. Ours reads the ota branch of this repo, through redwood-patches.
ifneq ($(IS_OFFICIAL),true)
PRODUCT_PACKAGES += \
    Updater

PRODUCT_PRODUCT_PROPERTIES += \
    net.pixelos.build_type=unofficial
endif
