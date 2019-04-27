package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.RectF;
import android.util.SparseArray;
import net.orangevertex.observerdroid.model.PersistentEntity;
import net.orangevertex.observerdroid.model.Space;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fetches space-related data from the database
 * Created by Petros Koutsolampros on 20/03/2017.
 */
public class SpaceDataSource {
    public static SpaceDataSource INSTANCE;
    private SQLiteDatabase database;
    private SparseArray<Space> allSpaces;

    private SpaceDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new SpaceDataSource(database);
    }

    public Space getSpaceFromID(int spaceID) {
        return getAllSpaces().get(spaceID);
    }

    public SparseArray<Space> getAllSpaces() {
        if (null == allSpaces) {
            allSpaces = new SparseArray<>();
            Cursor cursor = database.query(DatabaseStructure.Table.SPACES.toString(),
                    DatabaseStructure.Table.SPACES.getColumnStrings(), "",
                    null,
                    null, null, null);
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                int spaceID = cursor.getInt(
                        DatabaseStructure.Table.SPACES.getColumnIndex(
                                DatabaseStructure.Column.SPACES_ID
                        )
                );
                String alias = cursor.getString(
                        DatabaseStructure.Table.SPACES.getColumnIndex(
                                DatabaseStructure.Column.SPACES_ALIAS
                        )
                );
                allSpaces.put(spaceID, new Space(spaceID, alias));
                cursor.moveToNext();
            }
            cursor.close();
        }
        return allSpaces;
    }

    public List<PersistentEntity> getSpacePersistentEntities(int spaceID) {
        List<PersistentEntity> persistentEntities = new ArrayList<>();
        Cursor cursor = database.query(DatabaseStructure.Table.PERSISTENT_ENTITIES.toString(),
                DatabaseStructure.Table.PERSISTENT_ENTITIES.getColumnStrings(),
                DatabaseStructure.Column.PERSISTENT_ENTITIES_SPACE_ID.toString()
                        + " = " + spaceID,
                null,
                null, null, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            int id = cursor.getInt(
                    DatabaseStructure.Table.PERSISTENT_ENTITIES.getColumnIndex(
                            DatabaseStructure.Column.PERSISTENT_ENTITIES_ID
                    )
            );
            float posX = cursor.getFloat(
                    DatabaseStructure.Table.PERSISTENT_ENTITIES.getColumnIndex(
                            DatabaseStructure.Column.PERSISTENT_ENTITIES_POS_X
                    )
            );
            float posY = cursor.getFloat(
                    DatabaseStructure.Table.PERSISTENT_ENTITIES.getColumnIndex(
                            DatabaseStructure.Column.PERSISTENT_ENTITIES_POS_Y
                    )
            );
            int typeID = cursor.getInt(
                    DatabaseStructure.Table.PERSISTENT_ENTITIES.getColumnIndex(
                            DatabaseStructure.Column.PERSISTENT_ENTITIES_TYPE
                    )
            );
            persistentEntities.add(new PersistentEntity(id, posX, -posY, typeID));
            cursor.moveToNext();
        }
        cursor.close();
        return persistentEntities;
    }

    public float[] getSpaceLines(int spaceID) {
        Cursor cursor = Database.INSTANCE
                .getDatabase().rawQuery("SELECT line_string_id, idx, pos_x, pos_y" +
                                " FROM line_string_vertices" +
                                " WHERE line_string_id IN " +
                                "  (SELECT line_string_id FROM line_strings WHERE space_id = ?)" +
                                " ORDER BY line_string_id, idx"
                        , new String[]{String.valueOf(spaceID)});
        cursor.moveToFirst();
        List<Float> coordsList = new ArrayList<>();
        float prevPosX = 0;
        float prevPosY = 0;
        while (!cursor.isAfterLast()) {
            int index = cursor.getInt(1);
            float posX = cursor.getFloat(2);
            float posY = cursor.getFloat(3);
            if (index != 0) {
                coordsList.add(prevPosX);
                coordsList.add(-prevPosY);
                coordsList.add(posX);
                coordsList.add(-posY);
            }
            prevPosX = posX;
            prevPosY = posY;
            cursor.moveToNext();
        }

        cursor.close();
        float[] coords = new float[coordsList.size()];
        for (int i = 0; i < coords.length; i++)
            coords[i] = coordsList.get(i);
        return coords;
    }

    public RectF getSpaceBoundingBox(int spaceID) {
        Cursor cursor = Database.INSTANCE
                .getDatabase().rawQuery("SELECT min(pos_x) AS minX, max(pos_x) AS maxX, min(pos_y) AS minY, max(pos_y) AS maxY" +
                                " FROM line_string_vertices" +
                                " WHERE line_string_id IN " +
                                "  (SELECT line_string_id FROM line_strings WHERE space_id = ?)"
                        , new String[]{String.valueOf(spaceID)});
        cursor.moveToFirst();
        RectF boundingBox = new RectF(0, 0, 0, 0);
        boundingBox.left = cursor.getFloat(0);
        boundingBox.right = cursor.getFloat(1);
        boundingBox.bottom = cursor.getFloat(2);
        boundingBox.top = cursor.getFloat(3);
        cursor.close();
        return boundingBox;
    }
}
