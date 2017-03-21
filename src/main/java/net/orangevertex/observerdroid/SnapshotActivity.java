package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import net.orangevertex.observerdroid.model.ActivitySnapshot;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class SnapshotActivity extends Activity {

    private GLESSurfaceView mGLView;
    private ActivitySnapshot currentSnapshot;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        int snapshotID = intent.getIntExtra("snapshot_id", -1);
        if (snapshotID == -1) throw new NullPointerException("ActivitySnapshot ID not given");
        currentSnapshot = SnapshotDataSource.INSTANCE.getSnapshotFromID(snapshotID);

        // Create a GLSurfaceView instance and set it
        // as the ContentView for this Activity.
        mGLView = new GLESSurfaceView(this, currentSnapshot);
        setContentView(mGLView);
    }
}


