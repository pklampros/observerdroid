package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.format.DateFormat;
import android.util.SparseArray;
import net.orangevertex.observerdroid.model.ActivitySnapshot;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.TraceSnapshot;

import java.util.*;

/**
 * Provides data in relation to Snapshots
 * Created by Petros Koutsolampros on 20/03/2017.
 */
public class SnapshotDataSource {
    public static SnapshotDataSource INSTANCE;
    private SQLiteDatabase database;

    private SnapshotDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new SnapshotDataSource(database);
    }

    public Snapshot getSnapshotFromID(Integer snapshotID) {
        Cursor cursor = database.query(DatabaseStructure.Table.SNAPSHOTS.toString(),
                DatabaseStructure.Table.SNAPSHOTS.getColumnStrings(),
                DatabaseStructure.Column.SNAPSHOTS_ID.toString() + " = " + snapshotID,
                null,
                null, null, null);
        cursor.moveToFirst();
        Integer spaceID = cursor.getInt(
                DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOTS_SPACE_ID
                )
        );
        Integer day = cursor.getInt(
                DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOTS_DAY_ID
                )
        );
        Integer round = cursor.getInt(
                DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOTS_ROUND_ID
                )
        );
        Integer startTimestamp = cursor.getInt(
                DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOTS_START_TIMESTAMP
                )
        );
        Integer endTimestamp = cursor.getInt(
                DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOTS_END_TIMESTAMP
                )
        );
        cursor.close();
        Space space = SpaceDataSource.INSTANCE.getSpaceFromID(spaceID);
        return new TraceSnapshot(snapshotID, space, day, round, startTimestamp, endTimestamp);
    }

    public Map<String, Map<String, Map<String, Integer>>> getSnapshotHierarchy() {
        Map<String, Map<String, Map<String, Integer>>> hierarchy = new HashMap<>();
        Cursor cursor = database.query(DatabaseStructure.Table.SNAPSHOTS.toString(),
                DatabaseStructure.Table.SNAPSHOTS.getColumnStrings(),
                "",
                null,
                null, null, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            Integer snapshotID = cursor.getInt(
                    DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                            DatabaseStructure.Column.SNAPSHOTS_ID
                    )
            );
            Integer spaceID = cursor.getInt(
                    DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                            DatabaseStructure.Column.SNAPSHOTS_SPACE_ID
                    )
            );
            Long startTimestamp = cursor.getLong(
                    DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                            DatabaseStructure.Column.SNAPSHOTS_START_TIMESTAMP
                    )
            );
            System.out.println(startTimestamp);
            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(startTimestamp);
            String date = DateFormat.format("dd-MM-yyyy", cal).toString();
            if (!hierarchy.containsKey(date))
                hierarchy.put(date, new HashMap<String, Map<String, Integer>>());
            String time = DateFormat.format("hh:mm", cal).toString();
            Map<String, Map<String, Integer>> rounds = hierarchy.get(date);
            if (!rounds.containsKey(time))
                rounds.put(time, new HashMap<String, Integer>());
            Map<String, Integer> spaces = rounds.get(time);
            if (!spaces.containsKey(String.valueOf(spaceID)))
                spaces.put(String.valueOf(spaceID), snapshotID);

            cursor.moveToNext();
        }
        cursor.close();
        return hierarchy;
    }
}
