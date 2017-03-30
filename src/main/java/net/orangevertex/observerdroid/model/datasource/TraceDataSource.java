package net.orangevertex.observerdroid.model.datasource;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.model.Trace;

import java.util.Date;

/**
 * Created by Petros Koutsolampros on 28/03/2017.
 */
public class TraceDataSource {
    public static TraceDataSource INSTANCE;
    private SQLiteDatabase database;

    private TraceDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new TraceDataSource(database);
    }

    public Trace createTrace(float startX, float startY, int type, int snapshotID) {
        database.beginTransaction();

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.SNAPSHOT_TRACES_SNAPSHOT_ID.toString(), snapshotID);
        values.put(DatabaseStructure.Column.SNAPSHOT_TRACES_TYPE.toString(), type);

        final long rowid = database.insert(DatabaseStructure.Table.SNAPSHOT_TRACES.toString(), null,
                values);

        Cursor cursor = database.query(DatabaseStructure.Table.SNAPSHOT_TRACES.toString(),
                DatabaseStructure.Table.SNAPSHOT_TRACES.getColumnStrings(), "ROWID = " + rowid, null,
                null, null, null);
        cursor.moveToFirst();
        int traceID = cursor.getInt(DatabaseStructure.Table.SNAPSHOT_TRACES.getColumnIndex(
                DatabaseStructure.Column.SNAPSHOT_TRACES_ID
        ));
        Trace trace = new Trace(traceID);
        addVertexToTrace(traceID, startX, startY);
        cursor.close();
        database.endTransaction();
        return trace;
    }

    public int addVertexToTrace(int traceID, float x, float y) {
        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.TRACE_VERTICES_TRACE_ID.toString(), traceID);
        values.put(DatabaseStructure.Column.TRACE_VERTICES_POS_X.toString(), x);
        values.put(DatabaseStructure.Column.TRACE_VERTICES_POS_Y.toString(), y);
        values.put(DatabaseStructure.Column.TRACE_VERTICES_TIMESTAMP.toString(), new Date().getTime());

        final long rowid = database.insert(DatabaseStructure.Table.TRACE_VERTICES.toString(), null,
                values);

        Cursor cursor = database.query(DatabaseStructure.Table.TRACE_VERTICES.toString(),
                DatabaseStructure.Table.TRACE_VERTICES.getColumnStrings(), "ROWID = " + rowid, null,
                null, null, null);
        cursor.moveToFirst();
        int vertexID = cursor.getInt(DatabaseStructure.Table.TRACE_VERTICES.getColumnIndex(
                DatabaseStructure.Column.TRACE_VERTICES_VERTEX_ID
        ));
        cursor.close();

        return vertexID;
    }
}
