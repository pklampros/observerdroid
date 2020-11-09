package net.orangevertex.observerdroid.model.datasource;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.util.Log;

import net.orangevertex.observerdroid.util.FileUtils;
import net.orangevertex.observerdroid.util.MD5;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * General database class
 * Created by Petros Koutsolampros on 07/03/2017.
 */
public class Database {
    public static Database INSTANCE;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase sqliteDB;
    private static final String TAG = Database.class.getName();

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

    public boolean loadFromURI(Context context, Uri fileURI) {
//        Log.v(TAG, "Loading from file: " + fileURI.getAbsolutePath());
//        SharedPreferences prefs = context.getSharedPreferences("prefs", 0);
//        SharedPreferences.Editor editor = prefs.edit();
//        String newMD5 = MD5.fileToMD5(file);
//        String lastMD5 = prefs.getString("lastMD5", "");
        boolean loaded = true;
//        if (!lastMD5.equals(newMD5)) {
            try {
                // Some devices require that we close the database first before we overwrite it
//                dbHelper.getReadableDatabase().close();
                InputStream selectedFileInputStream =
                        context.getContentResolver().openInputStream(fileURI);


                if (selectedFileInputStream != null) {
                    OutputStream selectedFileOutputStream = new FileOutputStream(context.getDatabasePath(dbHelper.getDatabaseName()));
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = selectedFileInputStream.read(buffer)) > 0) {
                        selectedFileOutputStream.write(buffer, 0, length);
                    }
                    selectedFileOutputStream.flush();
                    selectedFileOutputStream.close();

                    selectedFileInputStream.close();

                }
//                editor.putString("lastMD5", newMD5);
            } catch (IOException e) {
                e.printStackTrace();
                loaded = false;
            }
//        } else {
//            Log.v(TAG, "File is the same as previously, skipping.");
//        }
        if(loaded) {
//            editor.apply();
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

        return(loaded);
    }

    public void exportDBToUri(Context context, Uri uri) {
        try {
            OutputStream selectedFileOutputStream = context.getContentResolver().openOutputStream(uri);


            if (selectedFileOutputStream != null) {
                InputStream selectedFileInputStream =
                        new FileInputStream(context.getDatabasePath(Database.INSTANCE.getDatabaseName()));
                byte[] buffer = new byte[1024];
                int length;
                while ((length = selectedFileInputStream.read(buffer)) > 0) {
                    selectedFileOutputStream.write(buffer, 0, length);
                }
                selectedFileOutputStream.flush();
                selectedFileOutputStream.close();

                selectedFileInputStream.close();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getDatabaseName() {
        return(dbHelper.getDatabaseName());
    }
}
