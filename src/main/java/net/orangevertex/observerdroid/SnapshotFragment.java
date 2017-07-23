package net.orangevertex.observerdroid;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.*;
import net.orangevertex.observerdroid.gl.model.GLESTraceSnapshot;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

/**
 * Activity rendering (in OpenGL) a snapshot
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class SnapshotFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int snapshotID = getArguments().getInt("snapshot_id", -1);
        if (snapshotID == -1) throw new NullPointerException("GLESActivitySnapshot ID not given");
        GLESTraceSnapshot currentSnapshot = new GLESTraceSnapshot(SnapshotDataSource.INSTANCE.getSnapshotFromID(snapshotID));

        setHasOptionsMenu(true);
        GLESSurfaceView mGLView = new GLESSurfaceView(getActivity(), currentSnapshot);
        return mGLView;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.snapshot, menu);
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


