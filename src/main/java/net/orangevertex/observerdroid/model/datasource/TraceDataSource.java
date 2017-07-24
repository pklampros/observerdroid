package net.orangevertex.observerdroid.model.datasource;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.model.Trace;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table.SNAPSHOT_TRACES;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.SNAPSHOT_TRACES_SNAPSHOT_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.SNAPSHOT_TRACES_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.SNAPSHOT_TRACES_TYPE;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table.TRACE_VERTICES;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.TRACE_VERTICES_TRACE_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.TRACE_VERTICES_VERTEX_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.TRACE_VERTICES_POS_X;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.TRACE_VERTICES_POS_Y;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.TRACE_VERTICES_TIMESTAMP;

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
        values.put(SNAPSHOT_TRACES_SNAPSHOT_ID.toString(), snapshotID);
        values.put(SNAPSHOT_TRACES_TYPE.toString(), type);

        final long rowid = database.insert(SNAPSHOT_TRACES.toString(), null,
                values);

        Cursor cursor = database.query(SNAPSHOT_TRACES.toString(),
                SNAPSHOT_TRACES.getColumnStrings(), "ROWID = " + rowid, null,
                null, null, null);
        cursor.moveToFirst();
        int traceID = cursor.getInt(SNAPSHOT_TRACES.getColumnIndex(
                SNAPSHOT_TRACES_ID
        ));

        Trace trace = Trace.createWithStartingPosition(traceID, startX, startY);
        addVertexToTrace(traceID, startX, startY);
        cursor.close();

        database.setTransactionSuccessful();
        database.endTransaction();
        return trace;
    }

    public int addVertexToTrace(int traceID, float x, float y) {
        ContentValues values = new ContentValues();
        values.put(TRACE_VERTICES_TRACE_ID.toString(), traceID);
        values.put(TRACE_VERTICES_POS_X.toString(), x);
        values.put(TRACE_VERTICES_POS_Y.toString(), y);
        values.put(TRACE_VERTICES_TIMESTAMP.toString(), new Date().getTime());

        final long rowid = database.insert(TRACE_VERTICES.toString(), null,
                values);

        Cursor cursor = database.query(TRACE_VERTICES.toString(),
                TRACE_VERTICES.getColumnStrings(), "ROWID = " + rowid, null,
                null, null, null);
        cursor.moveToFirst();
        int vertexID = cursor.getInt(TRACE_VERTICES.getColumnIndex(
                TRACE_VERTICES_VERTEX_ID
        ));
        cursor.close();

        return vertexID;
    }


    public List<Trace> getTracesForSnapshot(int snapshotID) {
        List<Trace> traces = new ArrayList<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(SNAPSHOT_TRACES.toString(),
                SNAPSHOT_TRACES.getColumnStrings(), SNAPSHOT_TRACES_SNAPSHOT_ID.toString() + " = ?",
                new String[]{String.valueOf(snapshotID)}, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                int traceID = cursor.getInt(SNAPSHOT_TRACES.getColumnIndex(
                        SNAPSHOT_TRACES_ID
                ));
                traces.add(new Trace(traceID));
                cursor.moveToNext();
            }

            cursor.close();
        }
        for (Trace trace : traces) {
            try (Cursor cursor = Database.INSTANCE.getDatabase().query(TRACE_VERTICES.toString(),
                    TRACE_VERTICES.getColumnStrings(), TRACE_VERTICES_TRACE_ID.toString() + " = ?",
                    new String[]{String.valueOf(trace.getIdInDB())}, null, null, TRACE_VERTICES_VERTEX_ID.toString())) {


                cursor.moveToFirst();
                while (!cursor.isAfterLast()) {
                    int vertexID = cursor.getInt(TRACE_VERTICES.getColumnIndex(
                            TRACE_VERTICES_VERTEX_ID
                    ));
                    int posX = cursor.getInt(TRACE_VERTICES.getColumnIndex(
                            TRACE_VERTICES_POS_X
                    ));
                    int posY = cursor.getInt(TRACE_VERTICES.getColumnIndex(
                            TRACE_VERTICES_POS_Y
                    ));
                    trace.addToPath(vertexID, posX, posY);
                    cursor.moveToNext();
                }
                trace.setPositionToLastOfPath();
                cursor.close();
            }
        }
        return traces;

    }

    public void removeTraceVerticesAbove(int idInDB, int vertexKey) {
        // TODO: bad design here as we are assuming that the vertex ids are in increasing order
        database.delete(TRACE_VERTICES.toString(),
                TRACE_VERTICES_TRACE_ID + " = ? AND " + TRACE_VERTICES_VERTEX_ID + " > ?",
                new String[]{String.valueOf(idInDB), String.valueOf(vertexKey)});
    }
}