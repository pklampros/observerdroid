package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.Window;
import net.orangevertex.observerdroid.gl.model.GLESTraceSnapshot;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

/**
 * Activity rendering (in OpenGL) a snapshot
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class SnapshotActivity extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        int snapshotID = intent.getIntExtra("snapshot_id", -1);
        if (snapshotID == -1) throw new NullPointerException("GLESActivitySnapshot ID not given");
        GLESTraceSnapshot currentSnapshot = new GLESTraceSnapshot(SnapshotDataSource.INSTANCE.getSnapshotFromID(snapshotID));

        getWindow().requestFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        getActionBar().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        getActionBar().setStackedBackgroundDrawable(new ColorDrawable(Color.parseColor("#550000ff")));
        getActionBar().setDisplayShowHomeEnabled(false);
        getActionBar().setDisplayShowTitleEnabled(false);


        GLESSurfaceView mGLView = new GLESSurfaceView(this, currentSnapshot);
        setContentView(mGLView);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.snapshot_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_refresh:
                break;
            case R.id.action_settings:
                break;
            default:
                break;
        }

        return true;
    }
}


