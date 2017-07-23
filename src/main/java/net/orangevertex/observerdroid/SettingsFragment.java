package net.orangevertex.observerdroid;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */
import android.os.Bundle;
import android.preference.PreferenceFragment;

public class SettingsFragment extends PreferenceFragment  {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.global_preferences);
    }
}
