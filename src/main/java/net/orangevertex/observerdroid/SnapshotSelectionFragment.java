package net.orangevertex.observerdroid;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.FragmentTransaction;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.Database;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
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

    private static final int OPEN_FILE_REQUEST_CODE = 201;
    private static final int OPEN_DIRECTORY_REQUEST_CODE = 202;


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
        final SparseBooleanArray snapshotHasEntities = SnapshotDataSource.INSTANCE.getSnapshotHasEntitiesMap();

        final ArrayList<Snapshot.Date> selectedDays = new ArrayList<>();

        ArrayList<Snapshot.Date> dayItems = new ArrayList<>();
        final ArrayAdapter<Snapshot.Date> dayAdapter = new ArrayAdapter<Snapshot.Date>(getActivity(),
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
                        if (snapshotHasTraces.get(snapshotID) || snapshotHasEntities.get(snapshotID)) {
                            completedSnapshots++;
                        }
                        assignedSnapshots++;
                    }
                }
                TextView snapshotitemopen = (TextView) convertView.findViewById(R.id.snapshotitemopen);
                if(selectedDays.size() > 0 && selectedDays.get(0) == date) {
                    snapshotitemopen.setVisibility(TextView.VISIBLE);
                } else {
                    snapshotitemopen.setVisibility(TextView.INVISIBLE);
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

        final ListView roundListView = (ListView) view.findViewById(R.id.round_list);
        ArrayList<Snapshot.Round> roundItems = new ArrayList<>();

        final ArrayList<Snapshot.Round> selectedRounds = new ArrayList<>();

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
                    if (snapshotHasTraces.get(snapshotID) || snapshotHasEntities.get(snapshotID)) {
                        completedSnapshots++;
                    }
                    assignedSnapshots++;

                }
                TextView snapshotitemopen = (TextView) convertView.findViewById(R.id.snapshotitemopen);
                if(selectedRounds.size() > 0 && selectedRounds.get(0) == round) {
                    snapshotitemopen.setVisibility(TextView.VISIBLE);
                } else {
                    snapshotitemopen.setVisibility(TextView.INVISIBLE);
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

                if (snapshotHasTraces.get(snapshotID) || snapshotHasEntities.get(snapshotID)) {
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
                selectedDays.clear();
                selectedDays.add(item);
                dayAdapter.notifyDataSetChanged();
                roundAdapter.clear();
                visibleRoundHierarchy = snapshotHierarchy.get(item);
                for (Snapshot.Round round : visibleRoundHierarchy.keySet()) {
                    roundAdapter.add(round);
                }
                roundAdapter.sort(Snapshot.roundComparator);
                spaceAdapter.clear();
            }
        });

        roundListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapter, View v, int position, long id) {
                Snapshot.Round item = (Snapshot.Round) adapter.getItemAtPosition(position);
                selectedRounds.clear();
                selectedRounds.add(item);
                roundAdapter.notifyDataSetChanged();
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

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        int shownSnapshotID = prefs.getInt("snapshot_id", -1);


        for (Map.Entry<Snapshot.Date, Map<Snapshot.Round, Map<Space, Integer>>> dateEntry :  snapshotHierarchy.entrySet()){
            for (Map.Entry<Snapshot.Round, Map<Space, Integer>> roundEntry :  dateEntry.getValue().entrySet()) {
                for (Integer snapshotID : roundEntry.getValue().values()) {
                    if (-1 != shownSnapshotID && shownSnapshotID == snapshotID) {
                        int dayPosition = dayAdapter.getPosition(dateEntry.getKey());
                        dayListView.performItemClick(
                                dayListView.getAdapter().getView(dayPosition, null, null),
                                dayPosition,
                                dayListView.getAdapter().getItemId(dayPosition));
                        int roundPosition = roundAdapter.getPosition(roundEntry.getKey());
                        roundListView.performItemClick(
                                roundListView.getAdapter().getView(roundPosition, null, null),
                                roundPosition,
                                roundListView.getAdapter().getItemId(roundPosition));
                    }
                }
            }
        }

    }

    private void switchToSnapshot(int snapshotID) {
        Bundle bundle = new Bundle();

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        prefs.edit().putInt("snapshot_id", snapshotID).commit();
        SnapshotFragment snapshotFragment = new SnapshotFragment();
        snapshotFragment.setArguments(bundle);

        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.replace(android.R.id.content, snapshotFragment, "SNAPSHOT");
        ft.addToBackStack("SNAPSHOT");
        ft.commit();

    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        menu.clear();
        inflater.inflate(R.menu.overview, menu);
    }

    private void restoreLocalFile(Uri localFileURI) {
        if (Database.INSTANCE.loadFromURI(getActivity(), localFileURI)) {
            // reset project-related preferences
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
            prefs.edit().putInt("snapshot_id", -1).commit();
            AlertDialog.Builder alertBuilder = new AlertDialog.Builder(getActivity());
            alertBuilder.setCancelable(true);
            alertBuilder.setTitle(getString(R.string.new_db_restart_app_title));
            alertBuilder.setMessage(R.string.new_db_restart_app_message);
            alertBuilder.show();
        } else {
            AlertDialog.Builder alertBuilder = new AlertDialog.Builder(getActivity());
            alertBuilder.setCancelable(true);
            alertBuilder.setTitle(getString(R.string.file_not_loaded_title));
            alertBuilder.setMessage(R.string.file_not_loaded_message);
            alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                public void onClick(DialogInterface dialog, int which) {
                    performFileSearch("Select data.db file");
                }
            });
            alertBuilder.show();
        }
    }

    private void performFileSearch(String messageTitle) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.setType("*/*");
//        String[] mimeTypes = new String[]{"application/x-binary,application/octet-stream"};
//        if (mimeTypes.length > 0) {
//            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
//        }

        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivityForResult(Intent.createChooser(intent, messageTitle), OPEN_FILE_REQUEST_CODE);
        } else {
//            Log.d("Unable to resolve Intent.ACTION_OPEN_DOCUMENT {}");
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, final Intent resultData) {
        if (requestCode == OPEN_FILE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                // The document selected by the user won't be returned in the intent.
                // Instead, a URI to that document will be contained in the return intent
                // provided to this method as a parameter.  Pull that uri using "resultData.getData()"
                if (resultData != null && resultData.getData() != null) {
//                    System.out.println(resultData.getData());
                    restoreLocalFile(resultData.getData());
                } else {
//                    Log.d("File uri not found {}");
                }
            } else {
//                Log.d("User cancelled file browsing {}");
            }
        } else if (requestCode == OPEN_DIRECTORY_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Database.INSTANCE.exportDBToUri(getActivity(), resultData.getData());
            }
        }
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
            case R.id.action_load_dataset:
                performFileSearch("Select data.db file");
                break;
            case R.id.action_export_data:

                File localDirectory = new File(Environment.getExternalStorageDirectory().getAbsolutePath(),
                        getResources().getString(R.string.app_name));
                if (!localDirectory.exists()) {
                    localDirectory.mkdirs();
                }
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.putExtra(Intent.EXTRA_TITLE, "export.db");
                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                intent.setType("*/*");

                startActivityForResult(intent, OPEN_DIRECTORY_REQUEST_CODE);
                break;
            default:
                break;
        }
        return true;
    }
}
