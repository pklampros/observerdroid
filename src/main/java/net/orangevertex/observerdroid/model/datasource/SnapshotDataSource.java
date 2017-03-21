package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.model.ActivitySnapshot;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.TraceSnapshot;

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
        cursor.close();
        Space space = SpaceDataSource.INSTANCE.getSpaceFromID(spaceID);
        return new TraceSnapshot(snapshotID, space, day, round);
    }
}
