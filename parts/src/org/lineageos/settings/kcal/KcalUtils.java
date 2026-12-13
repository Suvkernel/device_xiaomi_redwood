/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.kcal;

import android.os.SystemProperties;
import android.util.Log;

/**
 * Screen color from Suvkernel's KCAL controls (/sys/devices/platform/kcal_ctrl.0).
 * The app only sets properties; init.redwood.kcal.rc writes them to the kernel,
 * also at every boot. Values are in the kernel's own KCAL units.
 */
public final class KcalUtils {
    private static final String TAG = "KcalUtils";

    static final String PROP_ENABLE = "persist.sys.kcal.enable";
    static final String PROP_RGB = "persist.sys.kcal.rgb";
    static final String PROP_SAT = "persist.sys.kcal.sat";
    static final String PROP_HUE = "persist.sys.kcal.hue";
    static final String PROP_VAL = "persist.sys.kcal.val";
    static final String PROP_CONT = "persist.sys.kcal.cont";
    static final String PROP_INVERT = "persist.sys.kcal.invert";

    // Ranges of the kernel's KCAL files
    static final int RGB_MIN = 1;
    static final int RGB_MAX = 256;          // full channel
    static final int SAT_MIN = 128;          // grayscale
    static final int SAT_NEUTRAL = 255;
    static final int SAT_MAX = 383;          // twice the saturation
    static final int HUE_NEUTRAL = 0;
    static final int HUE_MAX = 1536;         // one full turn
    static final int VAL_MIN = 128;          // half the value
    static final int VAL_NEUTRAL = 255;
    static final int VAL_MAX = 383;
    static final int CONT_MIN = 128;         // flat gray
    static final int CONT_NEUTRAL = 255;
    static final int CONT_MAX = 383;         // twice the contrast

    // Degrees in the hue turn the kernel counts as HUE_MAX
    static final int HUE_DEGREES = 360;

    private KcalUtils() {}

    static boolean isEnabled() {
        return SystemProperties.getBoolean(PROP_ENABLE, false);
    }

    static boolean isInverted() {
        return SystemProperties.getBoolean(PROP_INVERT, false);
    }

    /** Red, green and blue, each RGB_MIN to RGB_MAX. */
    static int[] getRgb() {
        int[] rgb = { RGB_MAX, RGB_MAX, RGB_MAX };
        String[] parts = SystemProperties.get(PROP_RGB, "").trim().split("\\s+");
        if (parts.length != rgb.length) {
            return rgb;
        }
        try {
            for (int i = 0; i < rgb.length; i++) {
                rgb[i] = clamp(Integer.parseInt(parts[i]), RGB_MIN, RGB_MAX);
            }
        } catch (NumberFormatException e) {
            return new int[] { RGB_MAX, RGB_MAX, RGB_MAX };
        }
        return rgb;
    }

    static int getInt(String prop, int def, int min, int max) {
        return clamp(SystemProperties.getInt(prop, def), min, max);
    }

    static boolean setEnabled(boolean enabled) {
        return setProp(PROP_ENABLE, enabled ? "1" : "0");
    }

    static boolean setInverted(boolean inverted) {
        return setProp(PROP_INVERT, inverted ? "1" : "0");
    }

    static boolean setRgb(int[] rgb) {
        return setProp(PROP_RGB, clamp(rgb[0], RGB_MIN, RGB_MAX) + " "
                + clamp(rgb[1], RGB_MIN, RGB_MAX) + " " + clamp(rgb[2], RGB_MIN, RGB_MAX));
    }

    static boolean setInt(String prop, int value) {
        return setProp(prop, Integer.toString(value));
    }

    /** Puts every control back to the kernel's neutral value. */
    static boolean reset() {
        return setRgb(new int[] { RGB_MAX, RGB_MAX, RGB_MAX })
                && setInt(PROP_SAT, SAT_NEUTRAL)
                && setInt(PROP_HUE, HUE_NEUTRAL)
                && setInt(PROP_VAL, VAL_NEUTRAL)
                && setInt(PROP_CONT, CONT_NEUTRAL)
                && setInverted(false);
    }

    /** Returns false if the property could not be set (e.g. denied by SELinux). */
    private static boolean setProp(String key, String value) {
        try {
            SystemProperties.set(key, value);
        } catch (RuntimeException e) {
            Log.e(TAG, "Failed to set " + key, e);
            return false;
        }
        return true;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
