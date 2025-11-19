package com.rex.sms.hook.preference;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.rex.sms.hook.BuildConfig;
import com.rex.sms.hook.R;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class FragmentSettings extends PreferenceFragmentCompat {

    private static final Logger sLogger = LoggerFactory.getLogger(FragmentSettings.class);

    public static final String TAG = "GENERAL";

    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {
        setPreferencesFromResource(R.xml.preference_settings, rootKey);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sLogger.trace("");

        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());

        EditTextPreference prefsUri = getPreferenceScreen().findPreference("PREFS_DEFAULT_URI");
        if (prefsUri != null) {
            prefsUri.setText(prefs.getString("PREFS_DEFAULT_URI", BuildConfig.DEFAULT_WBS));
            prefsUri.setSummary(prefs.getString("PREFS_DEFAULT_URI", BuildConfig.DEFAULT_WBS));
            prefsUri.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    sLogger.trace("key=<{}> newValue=<{}>", preference.getKey(), newValue);
                    boolean allowUpdate = false;
                    try {
                        String uri = URI.create((String) newValue).toString();
                        if (!TextUtils.isEmpty(uri)) {
                            allowUpdate = true;
                        } else {
                            uri = BuildConfig.DEFAULT_WBS;
                            prefs.edit()
                                    .putString("PREFS_DEFAULT_URI", uri)
                                    .apply();
                        }
                        preference.setSummary(uri);
                    } catch (Exception ex) {
                        sLogger.warn("Failed to parse URI <{}> - {}", newValue, ex.getMessage());
                        Toast.makeText(getContext(), getString(R.string.settings_wbs_uri_invalid_template, newValue, ex.getMessage()), Toast.LENGTH_LONG).show();
                    }
                    return allowUpdate;
                }
            });
        }

        Preference prefsVersion = getPreferenceScreen().findPreference("PREFS_VERSION");
        if (prefsVersion != null) {
            prefsVersion.setSummary(BuildConfig.VERSION_NAME);
        }

        Preference prefsAbout = getPreferenceScreen().findPreference("PREFS_ABOUT");
        if (prefsAbout != null) {
            prefsAbout.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(@NonNull Preference preference) {
                    sLogger.trace("PREFS_ABOUT");
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.preferenceContent, new FragmentAbout())
                            .addToBackStack(null)
                            .commit();
                    return true;
                }
            });
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        sLogger.trace("");
    }

    @Override
    public void onStart() {
        super.onStart();
        sLogger.trace("");

        // Need specified the title, PreferenceFragmentCompat will not auto apply from PreferenceScreen title
        final ActionBar actionBar = ((AppCompatActivity) getActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.menu_settings);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        sLogger.trace("");
    }
}
