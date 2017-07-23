package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Map;

public class OverviewActivity extends Activity {
    private File localDirectory;

    private ArrayAdapter<Snapshot.Date> dayAdapter;
    private ArrayAdapter<Snapshot.Round> roundAdapter;
    private ArrayAdapter<Space> spaceAdapter;
    private Map<Snapshot.Round, Map<Space, Integer>> visibleRoundHierarchy;
    private Map<Space, Integer> visibleSpaceHierarchy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.overview_activity);
        localDirectory = new File(Environment.getExternalStorageDirectory().getAbsolutePath(), getResources().getString(R.string.app_name));
        if (!localDirectory.exists()) {
            localDirectory.mkdirs();
        }


        // Initialise database and data sources
        Database.createInstance(this);
        Database.INSTANCE.open();
        SpaceDataSource.createInstance(Database.INSTANCE);
        SnapshotDataSource.createInstance(Database.INSTANCE);
        TraceDataSource.createInstance(Database.INSTANCE);
        ActiveEntityDataSource.createInstance(Database.INSTANCE);

        // Restore local file if it exists
        restoreLocalFileIfExists();

        generateListItems();
    }

    public void switchToSnapshot(int snapshotID) {
        Intent intent = new Intent(this, SnapshotActivity.class);
        intent.putExtra("snapshot_id", snapshotID);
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

    void generateListItems() {
        ArrayList<Snapshot.Date> dayItems = new ArrayList<>();
        dayAdapter = new ArrayAdapter<Snapshot.Date>(this,
                android.R.layout.simple_list_item_1,
                dayItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Snapshot.Date date = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(date.getGUIString());
                return convertView;
            }
        };
        ListView dayListView = (ListView) findViewById(R.id.day_list);
        dayListView.setAdapter(dayAdapter);

        ArrayList<Snapshot.Round> roundItems = new ArrayList<>();
        roundAdapter = new ArrayAdapter<Snapshot.Round>(this,
                android.R.layout.simple_list_item_1,
                roundItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Snapshot.Round round = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(round.getGUIString());
                return convertView;
            }
        };
        ListView roundListView = (ListView) findViewById(R.id.round_list);
        roundListView.setAdapter(roundAdapter);

        ArrayList<Space> spaceItems = new ArrayList<>();
        spaceAdapter = new ArrayAdapter<Space>(this,
                android.R.layout.simple_list_item_1,
                spaceItems) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Space space = getItem(position);
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.snapshot_selection, parent, false);
                }
                TextView selection = (TextView) convertView.findViewById(R.id.selection);
                selection.setText(space.getAlias());
                return convertView;
            }
        };
        ListView spaceListView = (ListView) findViewById(R.id.space_list);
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
}
