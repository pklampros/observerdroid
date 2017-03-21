package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;
import net.orangevertex.observerdroid.model.datasource.Database;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;
import net.orangevertex.observerdroid.model.datasource.SpaceDataSource;

import java.io.File;

public class OverviewActivity extends Activity {
    File localDirectory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        localDirectory = new File(Environment.getExternalStorageDirectory().getAbsolutePath(), getResources().getString(R.string.app_name));
        if (!localDirectory.exists()) {
            localDirectory.mkdirs();
        }


        // Initialise database and data sources
        Database.createInstance(this);
        Database.INSTANCE.open();
        ActiveEntityDataSource.createInstance(Database.INSTANCE);
        SnapshotDataSource.createInstance(Database.INSTANCE);
        SpaceDataSource.createInstance(Database.INSTANCE);

        // Restore local file if it exists
        restoreLocalFileIfExists();


    }

    public void sendMessage(View view) {
        Intent intent = new Intent(this, SnapshotActivity.class);
        intent.putExtra("snapshot_id", 82);
        startActivity(intent);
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
}
