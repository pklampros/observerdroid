package net.orangevertex.observerdroid;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.view.*;
import net.orangevertex.observerdroid.model.Observation;
import net.orangevertex.observerdroid.model.datasource.*;

import java.io.File;

public class OverviewActivity extends Activity {
    private File localDirectory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        localDirectory = new File(Environment.getExternalStorageDirectory().getAbsolutePath(), getResources().getString(R.string.app_name));
        if (!localDirectory.exists()) {
            localDirectory.mkdirs();
        }

        // Initialise database and data sources
        Database.createInstance(this);
        Database.INSTANCE.open();

        // Restore local file if it exists
        restoreLocalFileIfExists();

        SpaceDataSource.createInstance(Database.INSTANCE);
        SnapshotDataSource.createInstance(Database.INSTANCE);
        TraceDataSource.createInstance(Database.INSTANCE);
        ActiveEntityDataSource.createInstance(Database.INSTANCE);
        ObservationDataSource.createInstance(Database.INSTANCE);
        Observation.createInstance();
        Observation.INSTANCE.setActiveEntityTypes(ObservationDataSource.INSTANCE.getActiveEntityTypes(),
                ObservationDataSource.INSTANCE.getDefaultActiveEntityType());


        getWindow().requestFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        getActionBar().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        getActionBar().setStackedBackgroundDrawable(new ColorDrawable(Color.parseColor("#550000ff")));
        getActionBar().setDisplayShowHomeEnabled(false);
        getActionBar().setDisplayShowTitleEnabled(false);

        getFragmentManager().beginTransaction()
                .replace(android.R.id.content, new SnapshotSelectionFragment())
                .commit();

        setContentView(R.layout.overview_activity);
    }

    public void restoreLocalFileIfExists() {
        File restore = new File(localDirectory, "data.db");
        if (restore.exists())
            Database.INSTANCE.loadFromFile(this, restore);
        restore.delete();
    }

    @Override
    protected void onResume() {
        Database.INSTANCE.open();
        super.onResume();
    }

    @Override
    protected void onPause() {
        //Database.INSTANCE.close();
        super.onPause();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.overview, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_settings:
                getFragmentManager().beginTransaction()
                        .replace(android.R.id.content, new SettingsFragment())
                        .addToBackStack(null)
                        .commit();
                return true;
        }
        return false;
    }
}
