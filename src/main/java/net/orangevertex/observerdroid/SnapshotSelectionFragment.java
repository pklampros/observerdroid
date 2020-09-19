package net.orangevertex.observerdroid;

import android.app.Fragment;
import android.app.FragmentTransaction;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

import java.util.ArrayList;
import java.util.Map;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */
public class SnapshotSelectionFragment extends Fragment {

    private ArrayAdapter<Snapshot.Round> roundAdapter;
    private ArrayAdapter<Space> spaceAdapter;
    private Map<Snapshot.Round, Map<Space, Integer>> visibleRoundHierarchy;
    private Map<Space, Integer> visibleSpaceHierarchy;
    private View view;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (container != null) {
            container.removeAllViews();
        }
        View fragmentView = inflater.inflate(R.layout.snapshot_selection_fragment, container, false);
        this.view = fragmentView;
        generateListItems();
        return fragmentView;
    }

    private void generateListItems() {

        final Map<Snapshot.Date, Map<Snapshot.Round, Map<Space, Integer>>> snapshotHierarchy =
                SnapshotDataSource.INSTANCE.getSnapshotHierarchy();
        final SparseBooleanArray snapshotHasTraces = SnapshotDataSource.INSTANCE.getSnapshotHasTracesMap();

        ArrayList<Snapshot.Date> dayItems = new ArrayList<>();
        ArrayAdapter<Snapshot.Date> dayAdapter = new ArrayAdapter<Snapshot.Date>(getActivity(),
                android.R.layout.simple_list_item_1,
                dayItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Snapshot.Date date = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection_item, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(date.getGUIString());

                Map<Snapshot.Round, Map<Space, Integer>> rdz = snapshotHierarchy.get(date);
                int completedSnapshots = 0;
                int assignedSnapshots = 0;
                for (Map<Space, Integer> rrrr : rdz.values()) {
                    for (Integer snapshotID : rrrr.values()) {
                        if (snapshotHasTraces.get(snapshotID)) {
                            completedSnapshots++;
                        }
                        assignedSnapshots++;
                    }
                }

                View complete = convertView.findViewById(R.id.item_complete);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)
                        complete.getLayoutParams();
                params.weight = completedSnapshots / (float) assignedSnapshots;
                complete.setLayoutParams(params);

                View incomplete = convertView.findViewById(R.id.item_incomplete);
                params = (LinearLayout.LayoutParams)
                        incomplete.getLayoutParams();
                params.weight = (assignedSnapshots - completedSnapshots) / (float) assignedSnapshots;
                incomplete.setLayoutParams(params);

                return convertView;
            }
        };
        ListView dayListView = (ListView) view.findViewById(R.id.day_list);
        dayListView.setAdapter(dayAdapter);

        ArrayList<Snapshot.Round> roundItems = new ArrayList<>();
        roundAdapter = new ArrayAdapter<Snapshot.Round>(getActivity(),
                android.R.layout.simple_list_item_1,
                roundItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Snapshot.Round round = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection_item, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(round.getGUIString());


                Map<Space, Integer> rrrr = visibleRoundHierarchy.get(round);
                int completedSnapshots = 0;
                int assignedSnapshots = 0;
                for (Integer snapshotID : rrrr.values()) {
                    if (snapshotHasTraces.get(snapshotID)) {
                        completedSnapshots++;
                    }
                    assignedSnapshots++;

                }

                View complete = convertView.findViewById(R.id.item_complete);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)
                        complete.getLayoutParams();
                params.weight = completedSnapshots / (float) assignedSnapshots;
                complete.setLayoutParams(params);

                View incomplete = convertView.findViewById(R.id.item_incomplete);
                params = (LinearLayout.LayoutParams)
                        incomplete.getLayoutParams();
                params.weight = (assignedSnapshots - completedSnapshots) / (float) assignedSnapshots;
                incomplete.setLayoutParams(params);

                return convertView;
            }
        };
        ListView roundListView = (ListView) view.findViewById(R.id.round_list);
        roundListView.setAdapter(roundAdapter);

        ArrayList<Space> spaceItems = new ArrayList<>();
        spaceAdapter = new ArrayAdapter<Space>(getActivity(),
                android.R.layout.simple_list_item_1,
                spaceItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Space space = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection_item, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(space.getAlias());


                Integer snapshotID = visibleSpaceHierarchy.get(space);
                int completedSnapshots = 0;
                int assignedSnapshots = 1;

                if (snapshotHasTraces.get(snapshotID)) {
                    completedSnapshots++;
                }


                View complete = convertView.findViewById(R.id.item_complete);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)
                        complete.getLayoutParams();
                params.weight = completedSnapshots / (float) assignedSnapshots;
                complete.setLayoutParams(params);

                View incomplete = convertView.findViewById(R.id.item_incomplete);
                params = (LinearLayout.LayoutParams)
                        incomplete.getLayoutParams();
                params.weight = (assignedSnapshots - completedSnapshots) / (float) assignedSnapshots;
                incomplete.setLayoutParams(params);


                return convertView;
            }
        };
        ListView spaceListView = (ListView) view.findViewById(R.id.space_list);
        spaceListView.setAdapter(spaceAdapter);

        for (Snapshot.Date date : snapshotHierarchy.keySet()) {
            dayAdapter.add(date);
        }
        dayAdapter.sort(Snapshot.dateComparator);
        dayListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                Snapshot.Date item = (Snapshot.Date) adapter.getItemAtPosition(position);
                roundAdapter.clear();
                visibleRoundHierarchy = snapshotHierarchy.get(item);
                for (Snapshot.Round round : visibleRoundHierarchy.keySet()) {
                    roundAdapter.add(round);
                }
                roundAdapter.sort(Snapshot.roundComparator);
            }
        });

        roundListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                Snapshot.Round item = (Snapshot.Round) adapter.getItemAtPosition(position);
                spaceAdapter.clear();
                visibleSpaceHierarchy = visibleRoundHierarchy.get(item);
                for (Space space : visibleSpaceHierarchy.keySet()) {
                    spaceAdapter.add(space);
                }
            }
        });
        spaceListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                Space item = (Space) adapter.getItemAtPosition(position);
                switchToSnapshot(visibleSpaceHierarchy.get(item));
            }
        });

    }

    private void switchToSnapshot(int snapshotID) {
        Bundle bundle = new Bundle();
        bundle.putInt("snapshot_id", snapshotID);

        SnapshotFragment snapshotFragment = new SnapshotFragment();
        snapshotFragment.setArguments(bundle);

        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.replace(android.R.id.content, snapshotFragment, "SNAPSHOT");
        ft.addToBackStack("SNAPSHOT");
        ft.commitAllowingStateLoss();

    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        menu.clear();
        inflater.inflate(R.menu.overview, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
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
            default:
                break;
        }
        return true;
    }
}
