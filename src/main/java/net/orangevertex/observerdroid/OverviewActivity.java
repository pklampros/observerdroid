package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import net.orangevertex.observerdroid.model.datasource.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Map;

public class OverviewActivity extends Activity {
    File localDirectory;

    ArrayAdapter<String> dayAdapter;
    ArrayAdapter<String> roundAdapter;
    ArrayAdapter<String> spaceAdapter;
    Map<String, Map<String, Integer>> visibleRoundHierarchy;
    Map<String, Integer> visibleSpaceHierarchy;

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
        TraceDataSource.createInstance(Database.INSTANCE);

        // Restore local file if it exists
        restoreLocalFileIfExists();


        ArrayList<String> dayItems = new ArrayList<>();
        dayAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                dayItems);
        ListView dayListView = (ListView) findViewById(R.id.day_list);
        dayListView.setAdapter(dayAdapter);

        ArrayList<String> roundItems = new ArrayList<>();
        roundAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                roundItems);
        ListView roundListView = (ListView) findViewById(R.id.round_list);
        roundListView.setAdapter(roundAdapter);

        ArrayList<String> spaceItems = new ArrayList<>();
        spaceAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                spaceItems);
        ListView spaceListView = (ListView) findViewById(R.id.space_list);
        spaceListView.setAdapter(spaceAdapter);

        final Map<String, Map<String, Map<String, Integer>>> snapshotHierarchy =
                SnapshotDataSource.INSTANCE.getSnapshotHierarchy();
        for (String date : snapshotHierarchy.keySet()) {
            dayAdapter.add(date);
        }
        dayListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                String item = (String) adapter.getItemAtPosition(position);
                roundAdapter.clear();
                visibleRoundHierarchy = snapshotHierarchy.get(item);
                for (String round : visibleRoundHierarchy.keySet()) {
                    roundAdapter.add(round);
                }
            }
        });

        roundListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                String item = (String) adapter.getItemAtPosition(position);
                spaceAdapter.clear();
                visibleSpaceHierarchy = visibleRoundHierarchy.get(item);
                for (String space : visibleSpaceHierarchy.keySet()) {
                    spaceAdapter.add(space);
                }
            }
        });
        final Context context = this;
        spaceListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                String item = (String) adapter.getItemAtPosition(position);
                Intent intent = new Intent(context, SnapshotActivity.class);
                intent.putExtra("snapshot_id", visibleSpaceHierarchy.get(item));
                startActivity(intent);
            }
        });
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
