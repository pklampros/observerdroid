package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.format.DateFormat;
import android.util.SparseArray;
import android.util.SparseBooleanArray;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;

import java.util.*;

/**
 * Provides data in relation to Snapshots
 * Created by Petros Koutsolampros on 20/03/2017.
 */
public class SnapshotDataSource {
    public static SnapshotDataSource INSTANCE;
    private final SQLiteDatabase database;
    private SparseArray<Snapshot> allSnapshots;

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
        return new Snapshot(snapshotID, space, day, round, startTimestamp, endTimestamp);
    }

    public SparseArray<Snapshot> getAllSnapshots() {
        if (null == allSnapshots) {
            allSnapshots = new SparseArray<>();
            try (Cursor cursor = database.query(DatabaseStructure.Table.SNAPSHOTS.toString(),
                    DatabaseStructure.Table.SNAPSHOTS.getColumnStrings(),
                    "",
                    null,
                    null, null,
                    DatabaseStructure.Column.SNAPSHOTS_START_TIMESTAMP.toString() + "," + DatabaseStructure.Column.SNAPSHOTS_SPACE_ID.toString())) {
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
                    Long startTimestamp = cursor.getLong(
                            DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                                    DatabaseStructure.Column.SNAPSHOTS_START_TIMESTAMP
                            )
                    );
                    Long endTimestamp = cursor.getLong(
                            DatabaseStructure.Table.SNAPSHOTS.getColumnIndex(
                                    DatabaseStructure.Column.SNAPSHOTS_END_TIMESTAMP
                            )
                    );
                    Space space = SpaceDataSource.INSTANCE.getSpaceFromID(spaceID);
                    allSnapshots.put(snapshotID, new Snapshot(snapshotID, space, day, round, startTimestamp, endTimestamp));
                    cursor.moveToNext();
                }
            }
        }
        return allSnapshots;
    }

    public SparseBooleanArray getSnapshotHasEntitiesMap() {
        SparseBooleanArray snapshotHasEntities = new SparseBooleanArray();
        for (int i = 0, n = getAllSnapshots().size(); i < n; i++) {
            int snapshotID = getAllSnapshots().keyAt(i);
            snapshotHasEntities.put(snapshotID, false);
            try (Cursor cursor = Database.INSTANCE.getDatabase().rawQuery(
                    "SELECT count(*) FROM " + DatabaseStructure.Table.SNAPSHOT_ACTIVITY_ENTITIES + " WHERE "
                            + DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID + " = ? ",
                    new String[]{String.valueOf(snapshotID)})) {


                cursor.moveToFirst();
                snapshotHasEntities.put(snapshotID, cursor.getInt(0) > 0);
            }
        }
        return snapshotHasEntities;
    }

    public SparseBooleanArray getSnapshotHasTracesMap() {
        SparseBooleanArray snapshotHasTraces = new SparseBooleanArray();
        for (int i = 0, n = getAllSnapshots().size(); i < n; i++) {
            int snapshotID = getAllSnapshots().keyAt(i);
            snapshotHasTraces.put(snapshotID, false);
            try (Cursor cursor = Database.INSTANCE.getDatabase().rawQuery(
                    "SELECT count(*) FROM " + DatabaseStructure.Table.SNAPSHOT_TRACES + " WHERE "
                            + DatabaseStructure.Column.SNAPSHOT_TRACES_SNAPSHOT_ID + " = ? ",
                    new String[]{String.valueOf(snapshotID)})) {


                cursor.moveToFirst();
                snapshotHasTraces.put(snapshotID, cursor.getInt(0) > 0);
            }
        }
        return snapshotHasTraces;
    }

    public Map<Snapshot.Date, Map<Snapshot.Round, Map<Space, Integer>>> getSnapshotHierarchy() {
        Map<Snapshot.Date, Map<Snapshot.Round, Map<Space, Integer>>> hierarchy = new HashMap<>();
        Map<String, Snapshot.Date> knownDates = new HashMap<>();

        Map<String, Snapshot.Round> knownRounds = new HashMap<>();
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);

        for (int i = 0, n = getAllSnapshots().size(); i < n; i++) {
            Snapshot snapshot = getAllSnapshots().valueAt(i);

            cal.setTimeInMillis(snapshot.getStartTimestamp());
            String dateString = DateFormat.format("dd-MM-yyyy", cal).toString();
            String roundString = DateFormat.format("hh:mm", cal).toString();


            Snapshot.Date date;
            if (!knownDates.containsKey(dateString)) {
                date = snapshot.new Date();
                knownDates.put(dateString, date);
            } else {
                date = knownDates.get(dateString);
            }
            if (!hierarchy.containsKey(date))
                hierarchy.put(date, new HashMap<Snapshot.Round, Map<Space, Integer>>());

            Map<Snapshot.Round, Map<Space, Integer>> rounds = hierarchy.get(date);

            Snapshot.Round round;
            if (!knownRounds.containsKey(roundString)) {
                round = snapshot.new Round();
                knownRounds.put(roundString, round);
            } else {
                round = knownRounds.get(roundString);
            }
            if (!rounds.containsKey(round))
                rounds.put(round, new HashMap<Space, Integer>());

            Map<Space, Integer> spaces = rounds.get(round);

            Space space = snapshot.getSpace();
            if (!spaces.containsKey(space))
                spaces.put(space, snapshot.getID());
        }
        return hierarchy;
    }

    public int getOtherSnapshotID(int dayID, int roundID, int snapshotID) {
        int otherSnapshotID = -1;
        try (Cursor cursor = Database.INSTANCE.getDatabase().rawQuery(
                "SELECT " + DatabaseStructure.Column.SNAPSHOTS_ID + " FROM " + DatabaseStructure.Table.SNAPSHOTS + " WHERE "
                        + DatabaseStructure.Column.SNAPSHOTS_DAY_ID + " = ? AND "
                        + DatabaseStructure.Column.SNAPSHOTS_ROUND_ID + " = ? AND "
                        + DatabaseStructure.Column.SNAPSHOTS_ID + " != ? ",
                new String[]{String.valueOf(dayID), String.valueOf(roundID), String.valueOf(snapshotID)})) {


            cursor.moveToFirst();
            if (!cursor.isAfterLast())
                otherSnapshotID = cursor.getInt(0);

        }
        return otherSnapshotID;
    }
}
