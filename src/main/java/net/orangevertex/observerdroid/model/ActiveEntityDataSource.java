package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class is the main data source for anything related to Active Entities
 */

import java.util.Date;
import java.util.List;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public class ActiveEntityDataSource {
    public static ActiveEntityDataSource INSTANCE;
    private final String findNextEntityIDQuery = "SELECT max((SELECT max(" + DatabaseStructure.Column.SNAPSHOT_ENTITIES_ID.toString()
            + ") FROM " + DatabaseStructure.Table.SNAPSHOT_ENTITIES.toString() + "),(SELECT max(" + DatabaseStructure.Column.PREDEFINED_ENTITIES_ID
            + ") FROM " + DatabaseStructure.Table.PREDEFINED_ENTITIES + ")) AS max_id";
    private final String findNextInteractionIDQuery = "SELECT max(" + DatabaseStructure.Column.INTERACTIONS_ID + ") FROM " + DatabaseStructure.Table.INTERACTIONS;
    // Database fields
    private SQLiteDatabase database;
    private final DatabaseHelper dbHelper;

    private ActiveEntityDataSource(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    void createDataSource(Context context) {
        INSTANCE = new ActiveEntityDataSource(context);
    }

    public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public ActiveEntity createActiveEntity(Integer id, float x, float y, int type, int state, int flagbit, int interaction, float angle, int snapshotID, int spaceID) {
        database.beginTransaction();
        Cursor cursor = database.rawQuery(findNextEntityIDQuery, null);
        cursor.moveToFirst();
        int newEntityPrimaryID = cursor.getInt(0) + 1;

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_ID.toString(), newEntityPrimaryID);
        if (null != id) {
            values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_PREDEFINED_ID.toString(), id);
        } else {
            values.putNull(DatabaseStructure.Column.SNAPSHOT_ENTITIES_PREDEFINED_ID.toString());
        }
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_SNAPSHOT_ID.toString(), snapshotID);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TYPE.toString(), type);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_STATE.toString(), state);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_ANGLE.toString(), angle);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_X.toString(), x);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_Y.toString(), y);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TIMESTAMP.toString(), new Date().getTime());


        database.insert(DatabaseStructure.Table.SNAPSHOT_ENTITIES.toString(), null,
                values);
        cursor = database.query(DatabaseStructure.Table.SNAPSHOT_ENTITIES.toString(),
                DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnStrings(), DatabaseStructure.Column.SNAPSHOT_ENTITIES_SNAPSHOT_ID + " = " + newEntityPrimaryID, null,
                null, null, null);
        cursor.moveToFirst();
        ActiveEntity newActivity = cursorToActiveEntity(cursor);
        cursor.close();
        database.endTransaction();
        return newActivity;
    }

    private ActiveEntity cursorToActiveEntity(Cursor cursor) {
        ActiveEntity activeEntity = new ActiveEntity();
        activeEntity.primaryID = (
                cursor.getInt(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_ID)));
        activeEntity.idInDB = (
                cursor.getInt(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_PREDEFINED_ID)));
        activeEntity.setType(
                cursor.getInt(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TYPE)));
        activeEntity.setStateTo(
                cursor.getInt(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_STATE)));
        activeEntity.setFlagBit(
                cursor.getInt(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_FLAG_BIT)));
        activeEntity.a = (
                cursor.getFloat(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_ANGLE)));
        activeEntity.x = (
                cursor.getFloat(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_X)));
        activeEntity.y = (
                cursor.getFloat(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_Y)));
        activeEntity.setTimestamp(
                cursor.getLong(DatabaseStructure.Table.SNAPSHOT_ENTITIES.getColumnIndex(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TIMESTAMP)));


        return activeEntity;
    }

    void updateEntity(ActiveEntity ae) {
        updateEntity(ae.getPrimaryIDAsStringArray(), ae.x, ae.y, ae.getTypeID(), ae.getState(), 0, 0, ae.comment);
    }

    private void updateEntity(String[] primaryIDAsStringArray, float x, float y, int type, int state, int flagbit, float angle, String comment) {

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TYPE.toString(), type);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_STATE.toString(), state);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_ANGLE.toString(), angle);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_X.toString(), x);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_POS_Y.toString(), y);
        values.put(DatabaseStructure.Column.SNAPSHOT_ENTITIES_TIMESTAMP.toString(), new Date().getTime());
        database.update(DatabaseStructure.Table.SNAPSHOT_ENTITIES.toString(), values, DatabaseStructure.Column.SNAPSHOT_ENTITIES_SNAPSHOT_ID.toString(),
                primaryIDAsStringArray);
    }

    void updateEntityInteraction(String[] primaryIDAsStringArray, int interactionID) {
        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.INTERACTION_ENTITIES_INTERACTION_ID.toString(), interactionID);
        database.update(DatabaseStructure.Table.INTERACTION_ENTITIES.toString(), values,
                DatabaseStructure.Column.INTERACTION_ENTITIES_ENTITY_ID.toString(), primaryIDAsStringArray);
    }

    int createInteraction(int snapshotID, List<ActiveEntity> entities) {

        database.beginTransaction();
        Cursor cursor = database.rawQuery(findNextInteractionIDQuery, null);
        cursor.moveToFirst();
        int newInteractionID = cursor.getInt(0) + 1;
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.INTERACTIONS_ID.toString(), newInteractionID);
        values.put(DatabaseStructure.Column.INTERACTIONS_SNAPSHOT_ID.toString(), snapshotID);
        values.put(DatabaseStructure.Column.INTERACTIONS_TYPE.toString(), 0); // currently type 0 until more are needed

        database.insert(DatabaseStructure.Table.INTERACTIONS.toString(), null,
                values);
        for (ActiveEntity entity : entities) {
            values = new ContentValues();
            values.put(DatabaseStructure.Column.INTERACTION_ENTITIES_INTERACTION_ID.toString(), newInteractionID);
            values.put(DatabaseStructure.Column.INTERACTION_ENTITIES_ENTITY_ID.toString(), entity.primaryID);

            database.insert(DatabaseStructure.Table.INTERACTION_ENTITIES.toString(), null,
                    values);
            updateEntityInteraction(entity.getPrimaryIDAsStringArray(), newInteractionID);
        }
        database.endTransaction();

        return newInteractionID;
    }

}
