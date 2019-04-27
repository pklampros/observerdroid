package net.orangevertex.observerdroid;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */

import android.os.Bundle;
import android.os.Environment;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import net.orangevertex.observerdroid.model.datasource.Database;
import net.orangevertex.observerdroid.util.FileUtils;

import java.io.File;

public class SettingsFragment extends PreferenceFragment {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.global_preferences);

        Preference button = findPreference(getString(R.string.exportDataPreference));
        button.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference preference) {
                File localDirectory = new File(Environment.getExternalStorageDirectory().getAbsolutePath(),
                        getResources().getString(R.string.app_name));
                if (!localDirectory.exists()) {
                    localDirectory.mkdirs();
                }
                File export = new File(localDirectory, "export.db");
                Database.INSTANCE.exportDB(getActivity(), export);
                return true;
            }
        });
    }
}
