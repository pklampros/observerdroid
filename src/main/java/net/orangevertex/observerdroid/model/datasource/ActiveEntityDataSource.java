package net.orangevertex.observerdroid.model.datasource;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.SparseArray;

import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column;
import net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table;


/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class is the main data source for anything related to Active Entities
 */
public class ActiveEntityDataSource {
    public static ActiveEntityDataSource INSTANCE;
    private final String findNextEntityIDQuery = "SELECT max(" + Column.SNAPSHOT_ACTIVITY_ENTITIES_ID.toString()
            + ") FROM " + Table.SNAPSHOT_ACTIVITY_ENTITIES.toString() + " AS max_id";
    private final String findNextInteractionIDQuery = "SELECT max(" + Column.COLLECTIONS_ID.toString() + ") FROM "
            + Table.COLLECTIONS.toString();
    private final String getCollectionSnapshotQuery = "SELECT " + Column.COLLECTIONS_SNAPSHOT_ID.toString() +
            " FROM " + Table.COLLECTIONS.toString() + " WHERE " + Column.COLLECTIONS_ID.toString() + " = ?";

    private final SQLiteDatabase database;

    private ActiveEntityDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new ActiveEntityDataSource(database);
    }

    private Cursor dbSelect(Table table, Column[] select, Column[] where, String[] args) {
        String[] cols = new String[select.length];
        for (int i = 0; i < select.length; i++) {
            cols[i] = select[i].toString();
        }
        StringBuilder whereClause = new StringBuilder();
        for (Column w : where) {
            if (w != where[0])
                whereClause.append(" AND ");
            whereClause.append(w.toString()).append(" = ?");
        }
        return database.query(table.toString(), cols, whereClause.toString(), args, null, null, null);
    }

    public ActiveEntity createActiveEntity(Integer persistentID, float x, float y, int type, int state, int flagbit,
                                           int interaction, float angle, int snapshotID, int spaceID) {
        database.beginTransaction();
        Cursor cursor = database.rawQuery(findNextEntityIDQuery, null);
        cursor.moveToFirst();
        int newEntityPrimaryID = cursor.getInt(0) + 1;

        ContentValues values = new ContentValues();
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_ID.toString(), newEntityPrimaryID);
        if (null != persistentID) {
            values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID.toString(), persistentID);
        } else {
            values.putNull(Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID.toString());
        }
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID.toString(), snapshotID);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE.toString(), type);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE.toString(), state);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE.toString(), angle);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X.toString(), x);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y.toString(), y);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP.toString(), new Date().getTime());


        database.insert(Table.SNAPSHOT_ACTIVITY_ENTITIES.toString(), null,
                values);

        database.setTransactionSuccessful();
        database.endTransaction();

        cursor = database.query(Table.SNAPSHOT_ACTIVITY_ENTITIES.toString(),
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnStrings(), Column.SNAPSHOT_ACTIVITY_ENTITIES_ID +
                        " = " + newEntityPrimaryID, null,
                null, null, null);
        cursor.moveToFirst();
        ActiveEntity newActivity = cursorToActiveEntity(cursor);
        cursor.close();
        return newActivity;
    }

    private ActiveEntity cursorToActiveEntity(Cursor cursor) {
        ActiveEntity activeEntity = new ActiveEntity();
        activeEntity.setPrimaryID(cursor.getInt(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_ID
                )
        ));
        activeEntity.setIdInDB(cursor.getInt(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID
                )
        ));
        activeEntity.setTypeFromTypeID(cursor.getInt(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE
                )
        ));
        activeEntity.setStateTo(cursor.getInt(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE
                )
        ));
        activeEntity.setFlagBit(cursor.getInt(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT
                )
        ));
        activeEntity.setComment(cursor.getString(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_USER_COMMENT
                )
        ));
        activeEntity.setA(cursor.getFloat(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE
                )
        ));
        activeEntity.setX(cursor.getFloat(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X
                )
        ));
        activeEntity.setY(cursor.getFloat(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y
                )
        ));
        activeEntity.setTimestamp(cursor.getLong(
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnIndex(
                        Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP
                )
        ));


        return activeEntity;
    }

    public void updateEntity(ActiveEntity ae) {
        updateEntity(ae.getPrimaryIDAsStringArray(), ae.getX(), ae.getY(), ae.getTypeID(),
                ae.getCurrStateID(), ae.getFlagBit(), 0, ae.getComment());
    }

    private void updateEntity(String[] primaryIDAsStringArray, float x, float y, int type,
                              int state, int flagbit, float angle, String comment) {

        ContentValues values = new ContentValues();
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE.toString(), type);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE.toString(), state);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT.toString(), flagbit);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_USER_COMMENT.toString(), comment);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE.toString(), angle);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X.toString(), x);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y.toString(), y);
        values.put(Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP.toString(), new Date().getTime());
        database.update(Table.SNAPSHOT_ACTIVITY_ENTITIES.toString(), values,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_ID.toString() + " = ?",
                primaryIDAsStringArray);
    }

    private void updateEntityInteraction(String[] primaryIDAsStringArray, int interactionID) {
        ContentValues values = new ContentValues();
        values.put(Column.COLLECTION_ENTITIES_INTERACTION_ID.toString(), interactionID);
        database.update(Table.COLLECTION_ENTITIES.toString(), values,
                Column.COLLECTION_ENTITIES_ENTITY_ID.toString() + " = ?", primaryIDAsStringArray);
    }

    public void removeEntityFromCollection(int entityID, int interactionID) {
        database.delete(Table.COLLECTION_ENTITIES.toString(),
                Column.COLLECTION_ENTITIES_ENTITY_ID.toString() + " = ? AND " +
                        Column.COLLECTION_ENTITIES_INTERACTION_ID.toString() + " = ?",
                new String[]{String.valueOf(entityID), String.valueOf(interactionID)});
    }

    private int getSingleNumberQuery(String query, String[] args) {
        Cursor cursor = database.rawQuery(query, args);
        cursor.moveToFirst();
        int result = cursor.getInt(0);
        cursor.close();
        return result;
    }

    public int createCollection(int snapshotID, List<ActiveEntity> entities) {
        database.beginTransaction();
        int newCollectionID = getSingleNumberQuery(findNextInteractionIDQuery, null) + 1;

        ContentValues values = new ContentValues();
        values.put(Column.COLLECTIONS_ID.toString(), newCollectionID);
        values.put(Column.COLLECTIONS_SNAPSHOT_ID.toString(), snapshotID);
        values.put(Column.COLLECTIONS_TYPE.toString(), 0); // currently type 0 until more are needed

        database.insert(Table.COLLECTIONS.toString(), null,
                values);

        // This method assumes that all entities have no collection
        addToCollection(newCollectionID, entities, false);
        database.setTransactionSuccessful();
        database.endTransaction();
        return newCollectionID;
    }

    public void addToCollection(int collectionID, List<ActiveEntity> entities, boolean removeFromExisting) {
        ContentValues values;
        for (ActiveEntity entity : entities) {

            if (removeFromExisting) {
                database.delete(Table.COLLECTION_ENTITIES.toString(),
                        Column.COLLECTION_ENTITIES_ENTITY_ID + " = ?",
                        entity.getPrimaryIDAsStringArray());
            }

            values = new ContentValues();
            values.put(Column.COLLECTION_ENTITIES_INTERACTION_ID.toString(), collectionID);
            values.put(Column.COLLECTION_ENTITIES_ENTITY_ID.toString(), entity.getPrimaryID());

            database.insert(Table.COLLECTION_ENTITIES.toString(), null,
                    values);
            updateEntityInteraction(entity.getPrimaryIDAsStringArray(), collectionID);
        }
    }

    public void removeCollection(int collectionID) {
        database.delete(Table.COLLECTIONS.toString(), Column.COLLECTIONS_ID + " = ?",
                new String[]{String.valueOf(collectionID)});
    }

    public List<ActiveEntity> getEntitiesForSnapshot(int snapshotID) {
        List<ActiveEntity> entities = new ArrayList<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(Table.SNAPSHOT_ACTIVITY_ENTITIES.toString(),
                Table.SNAPSHOT_ACTIVITY_ENTITIES.getColumnStrings(),
                Column.SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID.toString() + " = ?",
                new String[]{String.valueOf(snapshotID)}, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                entities.add(cursorToActiveEntity(cursor));
                cursor.moveToNext();
            }
        }
        return entities;
    }

    private List<Integer> getEntityIDsForCollection(int collectionID) {
        List<Integer> entityIDs = new ArrayList<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(Table.COLLECTION_ENTITIES.toString(),
                Table.COLLECTION_ENTITIES.getColumnStrings(), Column.COLLECTION_ENTITIES_INTERACTION_ID.toString() + " = ?",
                new String[]{String.valueOf(collectionID)}, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                int entityID = cursor.getInt(
                        Table.COLLECTION_ENTITIES.getColumnIndex(
                                Column.COLLECTION_ENTITIES_ENTITY_ID
                        )
                );
                entityIDs.add(entityID);
                cursor.moveToNext();
            }
        }
        return entityIDs;
    }

    public SparseArray<List<Integer>> getCollectionsForSnapshot(int snapshotID) {
        SparseArray<List<Integer>> collections = new SparseArray<>();
        try (Cursor cursor = Database.INSTANCE.getDatabase().query(Table.COLLECTIONS.toString(),
                Table.COLLECTIONS.getColumnStrings(), Column.COLLECTIONS_SNAPSHOT_ID.toString() + " = ?",
                new String[]{String.valueOf(snapshotID)}, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                int collectionID = cursor.getInt(
                        Table.COLLECTIONS.getColumnIndex(
                                Column.COLLECTIONS_ID
                        )
                );
                collections.put(collectionID, getEntityIDsForCollection(collectionID));
                cursor.moveToNext();
            }
        }
        return collections;
    }
}
