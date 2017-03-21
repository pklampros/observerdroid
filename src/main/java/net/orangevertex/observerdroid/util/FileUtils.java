package net.orangevertex.observerdroid.util;

import java.io.*;

/**
 * General file utilities
 * Created by Petros Koutsolampros on 07/03/2017.
 */
public class FileUtils {
    public static void copyFile(File src, File dst) throws IOException {
        InputStream in = new FileInputStream(src);
        OutputStream out = new FileOutputStream(dst);

        // Transfer bytes from in to out
        byte[] buf = new byte[1024];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }
}
