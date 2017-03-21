package net.orangevertex.observerdroid;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Created by Petros Koutsolampros on 20/03/2017.
 */
public class SpaceLinesCache implements Serializable {
    private final String spaceAlias;
    private final float[] lineCoords;

    SpaceLinesCache(String spaceAlias, float[] lineCoords) {
        this.spaceAlias = spaceAlias;
        this.lineCoords = lineCoords;
    }

    public static SpaceLinesCache load(Context context, String fileName)
            throws IOException, ClassNotFoundException {
        FileInputStream fis = context.openFileInput(fileName);
        ObjectInputStream is = new ObjectInputStream(fis);
        SpaceLinesCache spaceLinesCache = (SpaceLinesCache) is.readObject();
        is.close();
        fis.close();
        return spaceLinesCache;
    }

    public void save(Context context, String fileName) throws IOException {
        FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);
        ObjectOutputStream os = new ObjectOutputStream(fos);
        os.writeObject(this);
        os.close();
        fos.close();
    }
}
