package net.orangevertex.observerdroid;

import android.app.Fragment;
import android.app.FragmentTransaction;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

import java.util.ArrayList;
import java.util.Map;

/**
 * Created by Petros Koutsolampros on 23/07/2017.
 */
public class SnapshotSelectionFragment extends Fragment {

    private ArrayAdapter<Snapshot.Date> dayAdapter;
    private ArrayAdapter<Snapshot.Round> roundAdapter;
    private ArrayAdapter<Space> spaceAdapter;
    private Map<Snapshot.Round, Map<Space, Integer>> visibleRoundHierarchy;
    private Map<Space, Integer> visibleSpaceHierarchy;
    private View view;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View fragmentView = inflater.inflate(R.layout.snapshot_selection_fragment, container, false);
        this.view = fragmentView;
        generateListItems();
        return fragmentView;
    }

    void generateListItems() {
        ArrayList<Snapshot.Date> dayItems = new ArrayList<>();
        dayAdapter = new ArrayAdapter<Snapshot.Date>(getActivity(),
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
                return convertView;
            }
        };
        ListView spaceListView = (ListView) view.findViewById(R.id.space_list);
        spaceListView.setAdapter(spaceAdapter);

        final Map<Snapshot.Date, Map<Snapshot.Round, Map<Space, Integer>>> snapshotHierarchy =
                SnapshotDataSource.INSTANCE.getSnapshotHierarchy();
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

    public void switchToSnapshot(int snapshotID) {
        Bundle bundle = new Bundle();
        bundle.putInt("snapshot_id", snapshotID);

        SnapshotFragment snapshotFragment = new SnapshotFragment();
        snapshotFragment.setArguments(bundle);

        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.replace(android.R.id.content, snapshotFragment, "SNAPSHOT");
        ft.addToBackStack("SNAPSHOT");
        ft.commitAllowingStateLoss();

    }
}
