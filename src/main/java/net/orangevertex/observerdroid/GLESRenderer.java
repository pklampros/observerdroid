package net.orangevertex.observerdroid;

import android.database.Cursor;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import net.orangevertex.observerdroid.model.datasource.Database;
import net.orangevertex.observerdroid.model.Snapshot;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESRenderer implements GLSurfaceView.Renderer {

    private static final float minZoomFactor = 0.1f, maxZoomFactor = 20000f;
    private final float[] mMVPMatrix = new float[16];
    private float eyeX = 0.0f, eyeY = 0.0f, zoomFactor = 20000;
    private float ratio, iWidth, iHeight;
    private int /* width,*/ height;
    private GLESMultiLine mSquare;
    private GLESOctagon octa;
    private float[] ents;
    private Snapshot snapshot;

    public GLESRenderer(Snapshot snapshot) {
        this.snapshot = snapshot;
    }

    public static int loadShader(int type, String shaderCode) {

        // create a vertex shader type (GLES20.GL_VERTEX_SHADER)
        // or a fragment shader type (GLES20.GL_FRAGMENT_SHADER)
        int shader = GLES20.glCreateShader(type);

        // add the source code to the shader and compile it
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);

        return shader;
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        // Set the background frame color
        GLES20.glClearColor(1.0f, 1.0f, 1.0f, 1.0f);
        Database.INSTANCE.open();
        Cursor cursor = Database.INSTANCE
                .getDatabase().rawQuery("SELECT line_string_id, idx, pos_x, pos_y" +
                        " FROM line_string_vertices ORDER BY line_string_id, idx", null);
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
        coordsList.add(0f);
        coordsList.add(0f);
//        coordsList.add(39100.0f);
//        coordsList.add(124370.787021809f);
        coordsList.add(11867.6820229414f);
        coordsList.add(109363.368648766f);

        cursor.close();
        float[] coords = new float[coordsList.size()];
        for (int i = 0; i < coords.length; i++)
            coords[i] = coordsList.get(i);
        mSquare = new GLESMultiLine(coords);


        cursor = Database.INSTANCE
                .getDatabase().rawQuery("SELECT pos_x, pos_y" +
                        " FROM predefined", null);
        cursor.moveToFirst();
        ents = new float[cursor.getCount() * 2];
        int counter = -1;
        while (!cursor.isAfterLast()) {
            counter++;
            ents[counter * 2] = cursor.getFloat(0);
            ents[counter * 2 + 1] = -cursor.getFloat(1);
            cursor.moveToNext();
        }
        cursor.close();


        octa = new GLESOctagon();
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        for (int i = 0; i < ents.length; i += 2) {
            octa.draw(mMVPMatrix, new float[]{ents[i], ents[i + 1]});
        }
        mSquare.draw(mMVPMatrix);
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        setWindowData(width, height);
        GLES20.glViewport(0, 0, width, height);
        recalculateView();
    }

    /**
     * Converts touch coordinates into real-world coordinates
     *
     * @param x touch x coordinate
     * @param y touch y coordinate
     * @return [0] = real world x, [1] = real world y
     */
    public float[] getOrthographicTouch(float x, float y) {
        return new float[]{2 * (zoomFactor * ratio * (x * iWidth - 0.5f)) + eyeX, 2 * zoomFactor * ((height - y) * iHeight - 0.5f) + eyeY};
    }


    public void zoomBy(float dzf) {
        zoomFactor = Math.max(minZoomFactor, Math.min(zoomFactor * dzf, maxZoomFactor));
        recalculateView();
    }


    public void panBy(float dx, float dy) {
        eyeX -= 2 * zoomFactor * ratio * dx * iWidth;
        eyeY -= 2 * zoomFactor * dy * iHeight;
        recalculateView();
    }

    private void recalculateView() {
        float[] mProjectionMatrix = new float[16];
        float[] mViewMatrix = new float[16];
        Matrix.orthoM(mProjectionMatrix, 0, -zoomFactor * ratio, zoomFactor * ratio, zoomFactor, -zoomFactor, 3, 7);
        Matrix.setLookAtM(mViewMatrix, 0, eyeX, eyeY, 5, eyeX, eyeY, 0f, 0f, 1.0f, 0.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);
    }

    public void setWindowData(int width, int height) {
        //this.width = width;
        this.iWidth = 1f / width;
        this.height = height;
        this.iHeight = 1f / height;
        this.ratio = (float) width / height;
    }

}
