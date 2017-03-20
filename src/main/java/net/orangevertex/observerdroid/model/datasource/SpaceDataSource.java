package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.model.Space;

/**
 * Created by Petros Koutsolampros on 20/03/2017.
 */
public class SpaceDataSource {
    public static SpaceDataSource INSTANCE;
    SQLiteDatabase database;

    private SpaceDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new SpaceDataSource(database);
    }

    public Space getSpaceFromID(Integer spaceID) {
        Cursor cursor = database.query(DatabaseStructure.Table.SPACES.toString(),
                DatabaseStructure.Table.SPACES.getColumnStrings(),
                DatabaseStructure.Column.SPACES_ID.toString() + " = " + spaceID,
                null,
                null, null, null);
        cursor.moveToFirst();
        String alias = cursor.getString(
                DatabaseStructure.Table.SPACES.getColumnIndex(
                        DatabaseStructure.Column.SPACES_ALIAS
                )
        );
        cursor.close();
        return new Space(alias);
    }
}
