package net.orangevertex.observerdroid;


import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;

import androidx.annotation.Nullable;

import net.orangevertex.observerdroid.model.datasource.Database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */

public class SettingsFragment extends PreferenceFragment {


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setHasOptionsMenu(false);

        addPreferencesFromResource(R.xml.global_preferences);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);

        // add the title view at the top of the settings
        if (null != view) {
            ListView lv = (ListView) view.findViewById(android.R.id.list);
            if (null != lv) {
                ViewGroup.LayoutParams layoutParams = lv.getLayoutParams();
                if (layoutParams instanceof FrameLayout.LayoutParams) {
                    FrameLayout ll = (FrameLayout) lv.getParent();
                    View child = getActivity().getLayoutInflater().inflate(R.layout.preferences_title, null);
                    ll.addView(child, 0);
                } else {
                    LinearLayout ll = (LinearLayout) lv.getParent();
                    View child = getActivity().getLayoutInflater().inflate(R.layout.preferences_title, null);
                    ll.addView(child, 0);
                }
            }
        }
        return view;
    }
}
