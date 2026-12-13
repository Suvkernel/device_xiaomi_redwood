/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.kcal;

import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragment;
import androidx.preference.SwitchPreference;

import org.lineageos.settings.R;
import org.lineageos.settings.widget.SeekBarPreference;

public class KcalFragment extends PreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_ENABLE = "kcal_enable";
    private static final String KEY_RED = "kcal_red";
    private static final String KEY_GREEN = "kcal_green";
    private static final String KEY_BLUE = "kcal_blue";
    private static final String KEY_SAT = "kcal_sat";
    private static final String KEY_HUE = "kcal_hue";
    private static final String KEY_VAL = "kcal_val";
    private static final String KEY_CONT = "kcal_cont";
    private static final String KEY_INVERT = "kcal_invert";
    private static final String KEY_RESET = "kcal_reset";

    private static final int PERCENT = 100;

    private SwitchPreference mEnable;
    private SwitchPreference mInvert;
    private Preference mReset;
    // Red, green and blue sliders, in that order
    private final SeekBarPreference[] mRgb = new SeekBarPreference[3];
    private SeekBarPreference mSat;
    private SeekBarPreference mHue;
    private SeekBarPreference mVal;
    private SeekBarPreference mCont;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.kcal_settings);

        mEnable = findPreference(KEY_ENABLE);
        mEnable.setOnPreferenceChangeListener(this);
        mInvert = findPreference(KEY_INVERT);
        mInvert.setOnPreferenceChangeListener(this);

        mRgb[0] = setUpSlider(KEY_RED, KcalUtils.RGB_MIN, KcalUtils.RGB_MAX);
        mRgb[1] = setUpSlider(KEY_GREEN, KcalUtils.RGB_MIN, KcalUtils.RGB_MAX);
        mRgb[2] = setUpSlider(KEY_BLUE, KcalUtils.RGB_MIN, KcalUtils.RGB_MAX);
        mSat = setUpSlider(KEY_SAT, KcalUtils.SAT_MIN, KcalUtils.SAT_MAX);
        mHue = setUpSlider(KEY_HUE, KcalUtils.HUE_NEUTRAL, KcalUtils.HUE_MAX);
        mVal = setUpSlider(KEY_VAL, KcalUtils.VAL_MIN, KcalUtils.VAL_MAX);
        mCont = setUpSlider(KEY_CONT, KcalUtils.CONT_MIN, KcalUtils.CONT_MAX);

        mReset = findPreference(KEY_RESET);
        mReset.setOnPreferenceClickListener(preference -> {
            if (KcalUtils.reset()) {
                loadValues();
            }
            return true;
        });

        loadValues();
    }

    private SeekBarPreference setUpSlider(String key, int min, int max) {
        SeekBarPreference slider = findPreference(key);
        // The slider starts at 0, so its progress is the value minus min
        slider.setMax(max - min);
        slider.setOnPreferenceChangeListener(this);
        return slider;
    }

    /** Shows the values the properties hold now. */
    private void loadValues() {
        mEnable.setChecked(KcalUtils.isEnabled());
        mInvert.setChecked(KcalUtils.isInverted());

        int[] rgb = KcalUtils.getRgb();
        for (int i = 0; i < mRgb.length; i++) {
            mRgb[i].setProgress(rgb[i] - KcalUtils.RGB_MIN);
            updateRgbSummary(i, rgb[i]);
        }

        int sat = KcalUtils.getInt(KcalUtils.PROP_SAT, KcalUtils.SAT_NEUTRAL,
                KcalUtils.SAT_MIN, KcalUtils.SAT_MAX);
        mSat.setProgress(sat - KcalUtils.SAT_MIN);
        updateSatSummary(sat);

        int hue = KcalUtils.getInt(KcalUtils.PROP_HUE, KcalUtils.HUE_NEUTRAL,
                KcalUtils.HUE_NEUTRAL, KcalUtils.HUE_MAX);
        mHue.setProgress(hue - KcalUtils.HUE_NEUTRAL);
        updateHueSummary(hue);

        int val = KcalUtils.getInt(KcalUtils.PROP_VAL, KcalUtils.VAL_NEUTRAL,
                KcalUtils.VAL_MIN, KcalUtils.VAL_MAX);
        mVal.setProgress(val - KcalUtils.VAL_MIN);
        updateValSummary(val);

        int cont = KcalUtils.getInt(KcalUtils.PROP_CONT, KcalUtils.CONT_NEUTRAL,
                KcalUtils.CONT_MIN, KcalUtils.CONT_MAX);
        mCont.setProgress(cont - KcalUtils.CONT_MIN);
        updateContSummary(cont);

        updateEnabledState(mEnable.isChecked());
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == mEnable) {
            boolean enabled = (Boolean) newValue;
            if (!KcalUtils.setEnabled(enabled)) {
                return false;
            }
            updateEnabledState(enabled);
            return true;
        }
        if (preference == mInvert) {
            return KcalUtils.setInverted((Boolean) newValue);
        }

        int progress = (Integer) newValue;
        for (int i = 0; i < mRgb.length; i++) {
            if (preference == mRgb[i]) {
                int[] rgb = KcalUtils.getRgb();
                rgb[i] = progress + KcalUtils.RGB_MIN;
                if (!KcalUtils.setRgb(rgb)) {
                    return false;
                }
                updateRgbSummary(i, rgb[i]);
                return true;
            }
        }
        if (preference == mSat) {
            int sat = progress + KcalUtils.SAT_MIN;
            if (!KcalUtils.setInt(KcalUtils.PROP_SAT, sat)) {
                return false;
            }
            updateSatSummary(sat);
        } else if (preference == mHue) {
            int hue = progress + KcalUtils.HUE_NEUTRAL;
            if (!KcalUtils.setInt(KcalUtils.PROP_HUE, hue)) {
                return false;
            }
            updateHueSummary(hue);
        } else if (preference == mVal) {
            int val = progress + KcalUtils.VAL_MIN;
            if (!KcalUtils.setInt(KcalUtils.PROP_VAL, val)) {
                return false;
            }
            updateValSummary(val);
        } else if (preference == mCont) {
            int cont = progress + KcalUtils.CONT_MIN;
            if (!KcalUtils.setInt(KcalUtils.PROP_CONT, cont)) {
                return false;
            }
            updateContSummary(cont);
        }
        return true;
    }

    private void updateEnabledState(boolean enabled) {
        for (SeekBarPreference slider : mRgb) {
            slider.setEnabled(enabled);
        }
        mSat.setEnabled(enabled);
        mHue.setEnabled(enabled);
        mVal.setEnabled(enabled);
        mCont.setEnabled(enabled);
        mInvert.setEnabled(enabled);
        mReset.setEnabled(enabled);
    }

    private void updateRgbSummary(int channel, int value) {
        mRgb[channel].setSummary(getString(R.string.kcal_percent_summary,
                Math.round(value * (float) PERCENT / KcalUtils.RGB_MAX)));
    }

    // Saturation and contrast: their minimum is 0%, neutral is 100%
    private void updateSatSummary(int sat) {
        mSat.setSummary(getString(R.string.kcal_percent_summary, Math.round(
                (sat - KcalUtils.SAT_MIN) * (float) PERCENT
                        / (KcalUtils.SAT_NEUTRAL - KcalUtils.SAT_MIN))));
    }

    private void updateContSummary(int cont) {
        mCont.setSummary(getString(R.string.kcal_percent_summary, Math.round(
                (cont - KcalUtils.CONT_MIN) * (float) PERCENT
                        / (KcalUtils.CONT_NEUTRAL - KcalUtils.CONT_MIN))));
    }

    // Value scales the whole picture: neutral is 100%
    private void updateValSummary(int val) {
        mVal.setSummary(getString(R.string.kcal_percent_summary,
                Math.round(val * (float) PERCENT / KcalUtils.VAL_NEUTRAL)));
    }

    private void updateHueSummary(int hue) {
        mHue.setSummary(getString(R.string.kcal_hue_summary,
                Math.round(hue * (float) KcalUtils.HUE_DEGREES / KcalUtils.HUE_MAX)));
    }
}
