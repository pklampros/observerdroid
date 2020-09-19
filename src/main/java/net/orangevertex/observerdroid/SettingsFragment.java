package net.orangevertex.observerdroid;


import android.os.Bundle;
import android.os.Environment;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;

import net.orangevertex.observerdroid.model.datasource.Database;

import java.io.File;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */

public class SettingsFragment extends PreferenceFragment {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setHasOptionsMenu(false);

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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);

        // add the title view at the top of the settings
        if (null != view) {
            ListView lv = (ListView) view.findViewById(android.R.id.list);
            if (null != lv) {
                LinearLayout ll = (LinearLayout) lv.getParent();
                View child = getActivity().getLayoutInflater().inflate(R.layout.preferences_title, null);

                ll.addView(child, 0);
            }
        }
        return view;
    }
}
