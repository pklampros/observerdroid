package net.orangevertex.observerdroid.model.datasource;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * Database helper that handles creating and updating database
 * Created by petros on 16/02/2017.
 */

class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "observation.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TAG = DatabaseHelper.class.getName();


    DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    static int getDatabaseVersion() {
        return DATABASE_VERSION;
    }

    @Override
    public void onCreate(SQLiteDatabase database) {

        // the "android_metadata" table is required

        Log.v(TAG, "Creating database...");
        for (DatabaseStructure.Table table : DatabaseStructure.Table.values()) {
            database.execSQL(table.getCreateStatement());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(DatabaseHelper.class.getName(),
                "Upgrading database from version " + oldVersion + " to "
                        + newVersion + ", which will destroy all old data");
        for (DatabaseStructure.Table table : DatabaseStructure.Table.values()) {
            db.execSQL(table.getDeleteStatement());
        }
        onCreate(db);
    }
}
