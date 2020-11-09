package net.orangevertex.observerdroid;

import android.app.Fragment;
import android.app.FragmentTransaction;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import net.orangevertex.observerdroid.gl.GLESSurfaceView;
import net.orangevertex.observerdroid.gl.model.GLESActivitySnapshot;
import net.orangevertex.observerdroid.gl.model.GLESSnapshot;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

/**
 * Activity rendering (in OpenGL) a snapshot
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class SnapshotFragment extends Fragment {
    private GLESSnapshot currentSnapshot;
    private GLESSurfaceView mGLView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        int snapshotID = prefs.getInt("snapshot_id", -1);
        if (snapshotID == -1) throw new NullPointerException("GLESActivitySnapshot ID not given");
        currentSnapshot = new GLESActivitySnapshot(SnapshotDataSource.INSTANCE.getSnapshotFromID(snapshotID));
        currentSnapshot.setContext(getActivity());

        setHasOptionsMenu(true);

        mGLView = new GLESSurfaceView(getActivity(), currentSnapshot);
        if (getArguments().containsKey("zoomFactor"))
            mGLView.setZoomFactor(getArguments().getFloat("zoomFactor", -1));
        if (getArguments().containsKey("eyeX"))
            mGLView.setEyeX(getArguments().getFloat("eyeX", -1));
        if (getArguments().containsKey("eyeY"))
            mGLView.setEyeY(getArguments().getFloat("eyeY", -1));
        return mGLView;
    }

    @Override
    public void onPause() {
        if (null != currentSnapshot) {
            currentSnapshot.parentFragmentPaused(getActivity());
        }
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (null != currentSnapshot) {
            currentSnapshot.parentFragmentResumed(getActivity());
        }
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        menu.clear();
        inflater.inflate(R.menu.snapshot, menu);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        if(prefs.getBoolean("display_next_previous_floor_preference", false)) {
            MenuItem item = menu.findItem(R.id.action_switch_floors);
            if (item != null) {
                item.setVisible(true);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_switch_floors:
                int otherSnapshotID = SnapshotDataSource.INSTANCE.getOtherSnapshotID(
                        currentSnapshot.getSnapshot().day, currentSnapshot.getSnapshot().round, currentSnapshot.getSnapshot().getID());
                int spaceID = SnapshotDataSource.INSTANCE.getAllSnapshots().get(otherSnapshotID).getSpace().getID();
                Bundle bundle = new Bundle();
                bundle.putInt("snapshot_id", otherSnapshotID);
//                bundle.putFloat("eyeX", mGLView.getEyeX());
//                bundle.putFloat("eyeY", mGLView.getEyeY() + spaceID > currentSnapshot.getSnapshot().getSpace().getID() ? -26908 : 26908);
//                bundle.putFloat("eyeY", mGLView.getEyeY());
//                bundle.putFloat("zoomFactor", mGLView.getZoomFactor());
//                bundle.putInt("activeTrace", otherSnapshotID);

                SnapshotFragment snapshotFragment = new SnapshotFragment();
                snapshotFragment.setArguments(bundle);

                FragmentTransaction ft = getFragmentManager().beginTransaction();
                ft.replace(android.R.id.content, snapshotFragment, "SNAPSHOT");
                ft.addToBackStack("SNAPSHOT");
                ft.commitAllowingStateLoss();
                break;
            case R.id.action_settings:
                getFragmentManager().beginTransaction()
                        .replace(android.R.id.content, new SettingsFragment())
                        .addToBackStack(null)
                        .commit();
                break;
            case R.id.action_help:
                getFragmentManager().beginTransaction()
                        .replace(android.R.id.content, new HelpFragment())
                        .addToBackStack(null)
                        .commit();
                break;
            case R.id.action_toggle_legend:
                mGLView.showLegend(getActivity(), R.drawable.observerdroid_llegenda);
            default:
                break;
        }

        return true;
    }
}


