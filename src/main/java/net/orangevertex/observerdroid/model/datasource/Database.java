package net.orangevertex.observerdroid.model.datasource;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import net.orangevertex.observerdroid.util.FileUtils;
import net.orangevertex.observerdroid.util.MD5;

import java.io.File;
import java.io.IOException;

/**
 * General database class
 * Created by Petros Koutsolampros on 07/03/2017.
 */
public class Database {
    public static Database INSTANCE;
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase sqliteDB;

    private Database(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public static void createInstance(Context context) {
        if (null == INSTANCE) INSTANCE = new Database(context);
    }

    public void open() throws SQLException {
        sqliteDB = dbHelper.getWritableDatabase();
    }

    SQLiteDatabase getDatabase() {
        return sqliteDB;
    }

    public void close() {
        dbHelper.close();
    }

    public void loadFromFile(Context context, File file) {
        SharedPreferences prefs = context.getSharedPreferences("prefs", 0);
        SharedPreferences.Editor editor = prefs.edit();
        String newMD5 = MD5.fileToMD5(file);
        String lastMD5 = prefs.getString("lastMD5", "");
        if (!lastMD5.equals(newMD5)) {
            try {
                FileUtils.copyFile(file, context.getDatabasePath(dbHelper.getDatabaseName()));
                editor.putString("lastMD5", newMD5);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        editor.apply();
        Cursor cursor = sqliteDB.rawQuery("select DISTINCT tbl_name from sqlite_master where tbl_name = 'android_metadata'", null);
        if (cursor.getCount() == 0) {
            // the table is missing, so we need to re-create it
            sqliteDB.execSQL(
                    "CREATE TABLE \"android_metadata\" (\"locale\" TEXT DEFAULT 'en_US')");
            sqliteDB.execSQL(
                    "INSERT INTO \"android_metadata\" VALUES ('en_US')");
        }
        if (sqliteDB.getVersion() != DatabaseHelper.getDatabaseVersion()) {
            throw new RuntimeException("Wrong version of existing database");
            //sqliteDB.setVersion(DatabaseHelper.getDatabaseVersion());
        }

        cursor.close();
    }

    public void exportDB(Context context, File file) {
        try {
            FileUtils.copyFile(context.getDatabasePath(dbHelper.getDatabaseName()), file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
