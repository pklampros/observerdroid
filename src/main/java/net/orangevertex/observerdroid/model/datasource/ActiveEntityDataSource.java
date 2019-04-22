package net.orangevertex.observerdroid.model.datasource;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.model.ActiveEntity;

import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table.SNAPSHOT_ACTIVITY_ENTITIES;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class is the main data source for anything related to Active Entities
 */
public class ActiveEntityDataSource {
    public static ActiveEntityDataSource INSTANCE;
    private final String findNextEntityIDQuery = "SELECT max(" + SNAPSHOT_ACTIVITY_ENTITIES_ID.toString()
            + ") FROM " + SNAPSHOT_ACTIVITY_ENTITIES.toString() + " AS max_id";
    private final String findNextInteractionIDQuery = "SELECT max(" + DatabaseStructure.Column.COLLECTIONS_ID + ") FROM " + DatabaseStructure.Table.COLLECTIONS;

    private SQLiteDatabase database;


    private ActiveEntityDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new ActiveEntityDataSource(database);
    }


    public ActiveEntity createActiveEntity(Integer persistentID, float x, float y, int type, int state, int flagbit, int interaction, float angle, int snapshotID, int spaceID) {
        database.beginTransaction();
        Cursor cursor = database.rawQuery(findNextEntityIDQuery, null);
        cursor.moveToFirst();
        int newEntityPrimaryID = cursor.getInt(0) + 1;

        ContentValues values = new ContentValues();
        values.put(SNAPSHOT_ACTIVITY_ENTITIES_ID.toString(), newEntityPrimaryID);
        if (null != persistentID) {
            values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID.toString(), persistentID);
        } else {
            values.putNull(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID.toString());
        }
        values.put(SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID.toString(), snapshotID);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE.toString(), type);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE.toString(), state);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE.toString(), angle);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X.toString(), x);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y.toString(), y);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP.toString(), new Date().getTime());


        database.insert(SNAPSHOT_ACTIVITY_ENTITIES.toString(), null,
                values);

        database.setTransactionSuccessful();
        database.endTransaction();

        cursor = database.query(SNAPSHOT_ACTIVITY_ENTITIES.toString(),
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnStrings(), SNAPSHOT_ACTIVITY_ENTITIES_ID + " = " + newEntityPrimaryID, null,
                null, null, null);
        cursor.moveToFirst();
        ActiveEntity newActivity = cursorToActiveEntity(cursor);
        cursor.close();
        return newActivity;
    }

    private ActiveEntity cursorToActiveEntity(Cursor cursor) {
        ActiveEntity activeEntity = new ActiveEntity();
        activeEntity.setPrimaryID(cursor.getInt(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        SNAPSHOT_ACTIVITY_ENTITIES_ID
                )
        ));
        activeEntity.setIdInDB(cursor.getInt(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID
                )
        ));
        activeEntity.setTypeFromTypeID(cursor.getInt(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE
                )
        ));
        activeEntity.setStateTo(cursor.getInt(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE
                )
        ));
        activeEntity.setFlagBit(cursor.getInt(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT
                )
        ));
        activeEntity.setA(cursor.getFloat(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE
                )
        ));
        activeEntity.setX(cursor.getFloat(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X
                )
        ));
        activeEntity.setY(cursor.getFloat(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y
                )
        ));
        activeEntity.setTimestamp(cursor.getLong(
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP
                )
        ));


        return activeEntity;
    }

    public void updateEntity(ActiveEntity ae) {
        updateEntity(ae.getPrimaryIDAsStringArray(), ae.getX(), ae.getY(), ae.getTypeID(), ae.getCurrStateID(), 0, 0, ae.getComment());
    }

    private void updateEntity(String[] primaryIDAsStringArray, float x, float y, int type, int state, int flagbit, float angle, String comment) {

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE.toString(), type);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE.toString(), state);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE.toString(), angle);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X.toString(), x);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y.toString(), y);
        values.put(DatabaseStructure.Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP.toString(), new Date().getTime());
        database.update(SNAPSHOT_ACTIVITY_ENTITIES.toString(), values, SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID.toString(),
                primaryIDAsStringArray);
    }

    public void updateEntityInteraction(String[] primaryIDAsStringArray, int interactionID) {
        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.COLLECTION_ENTITIES_INTERACTION_ID.toString(), interactionID);
        database.update(DatabaseStructure.Table.COLLECTION_ENTITIES.toString(), values,
                DatabaseStructure.Column.COLLECTION_ENTITIES_ENTITY_ID.toString(), primaryIDAsStringArray);
    }

    int createInteraction(int snapshotID, List<ActiveEntity> entities) {

        database.beginTransaction();
        Cursor cursor = database.rawQuery(findNextInteractionIDQuery, null);
        cursor.moveToFirst();
        int newInteractionID = cursor.getInt(0) + 1;
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(DatabaseStructure.Column.COLLECTIONS_ID.toString(), newInteractionID);
        values.put(DatabaseStructure.Column.COLLECTIONS_SNAPSHOT_ID.toString(), snapshotID);
        values.put(DatabaseStructure.Column.COLLECTIONS_TYPE.toString(), 0); // currently type 0 until more are needed

        database.insert(DatabaseStructure.Table.COLLECTIONS.toString(), null,
                values);
        for (ActiveEntity entity : entities) {
            values = new ContentValues();
            values.put(DatabaseStructure.Column.COLLECTION_ENTITIES_INTERACTION_ID.toString(), newInteractionID);
            values.put(DatabaseStructure.Column.COLLECTION_ENTITIES_ENTITY_ID.toString(), entity.getPrimaryID());

            database.insert(DatabaseStructure.Table.COLLECTION_ENTITIES.toString(), null,
                    values);
            updateEntityInteraction(entity.getPrimaryIDAsStringArray(), newInteractionID);
        }
        database.endTransaction();

        return newInteractionID;
    }

    public List<ActiveEntity> getEntitiesForSnapshot(int snapshotID) {
        List<ActiveEntity> entities = new ArrayList<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(SNAPSHOT_ACTIVITY_ENTITIES.toString(),
                SNAPSHOT_ACTIVITY_ENTITIES.getColumnStrings(), SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID.toString() + " = ?",
                new String[]{String.valueOf(snapshotID)}, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                entities.add(cursorToActiveEntity(cursor));
                cursor.moveToNext();
            }
        }
        return entities;
    }
}
