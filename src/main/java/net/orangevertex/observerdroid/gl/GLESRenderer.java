package net.orangevertex.observerdroid.gl;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RectF;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.preference.PreferenceManager;

import net.orangevertex.observerdroid.R;
import net.orangevertex.observerdroid.gl.drawable.GLESMultiLine;
import net.orangevertex.observerdroid.gl.drawable.GLESTexture;
import net.orangevertex.observerdroid.gl.model.GLESSnapshot;
import net.orangevertex.observerdroid.gl.model.GLESTraceSnapshot;
import net.orangevertex.observerdroid.model.datasource.Database;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Main renderer for rendering snapshots in OpenGL
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESRenderer implements GLSurfaceView.Renderer {

    private static final float minZoomFactor = 0.1f, maxZoomFactor = 20000f;
    private final float[] mMVPMatrix = new float[16];
    private final float[] vMVPMatrix = new float[16];
    float mouseX, mouseY;
    private float eyeX = 0.0f, eyeY = 0.0f, zoomFactor = 20000;
    private float ratio, iWidth, iHeight;
    private GLESSnapshot snapshot;
    private GLESTexture legend = null;
    private GLESMultiLine overlay = null;
    private Context legendContext = null;
    private int legendResourceID = -1;

    private boolean eyeXexternal, eyeYexternal, zoomFactorExternal;

    GLESRenderer(Context context, GLESSnapshot snapshot) {
        this.snapshot = snapshot;
        preferencesUpdated(context);
    }

    public GLESRenderer() {
        // dummy constructor
    }

    public void preferencesUpdated(Context context) {
        if (snapshot instanceof GLESTraceSnapshot) {
            int def = context.getResources().getInteger(R.integer.trail_fade_seconds_default);
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            ((GLESTraceSnapshot) snapshot).setFadeLife(Integer.parseInt(prefs.getString(
                    "trail_fade_seconds", String.valueOf(def))));
        }
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        // Set the background frame color
        GLES20.glClearColor(1.0f, 1.0f, 1.0f, 1.0f);
        Database.INSTANCE.open();
        snapshot.initGL();

        RectF boundingBox = snapshot.getBoundingBox();
        if (!zoomFactorExternal) {
            if (boundingBox.height() > boundingBox.width())
                zoomFactor = boundingBox.height() * .5f;
            else
                zoomFactor = boundingBox.width() * .5f;
        }
        if (!eyeXexternal)
            eyeX = +boundingBox.centerX();
        if (!eyeYexternal)
            eyeY = -boundingBox.centerY();

        GLES20.glLineWidth(2);
    }

    public void generateOverlay() {
        overlay = new GLESMultiLine(new float[]{
                -vMVPMatrix[0], -vMVPMatrix[5],
                -vMVPMatrix[0], vMVPMatrix[5],
                vMVPMatrix[0], vMVPMatrix[5],
                vMVPMatrix[0], -vMVPMatrix[5]
        }, GLES20.GL_TRIANGLE_FAN);
        overlay.color[0] = overlay.color[1] = overlay.color[2] = 1;
        overlay.color[3] = 0.85f;
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        snapshot.draw(mMVPMatrix);
        if (snapshot.hasOverlay()) {
            if (null == overlay) {
                generateOverlay();
            }
            overlay.draw(vMVPMatrix);
        }
        snapshot.drawOverlay(mMVPMatrix);
        if (null == legend && null != legendContext) {
            legend = new GLESTexture(legendContext, -0.4f, -0.3f, 0.8f, 0.6f, legendResourceID);
            if (null == overlay) {
                generateOverlay();
            }
        }
        if (null != legend) {
            overlay.draw(vMVPMatrix);
            legend.draw(vMVPMatrix);
        }
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        setWindowData(width, height);
        GLES20.glViewport(0, 0, width, height);
        recalculateView();
        vMVPMatrix[0] = 1;
        vMVPMatrix[5] = -1.0f * width / height;
        vMVPMatrix[10] = 1;
        vMVPMatrix[15] = 1;
    }

    /**
     * Converts touch coordinates into real-world coordinates
     *
     * @param x touch x coordinate
     * @param y touch y coordinate
     * @return [0] = real world x, [1] = real world y
     */
    public float[] getOrthographicTouch(float x, float y) {
        return new float[]{2 * (zoomFactor * ratio * (x * iWidth - 0.5f)) + eyeX,
                2 * zoomFactor * ((y) * iHeight - 0.5f) + eyeY};
    }


    void zoomBy(float dzf) {
        zoomFactor = Math.max(minZoomFactor, Math.min(zoomFactor * dzf, maxZoomFactor));
        recalculateView();
    }


    void panBy(float dx, float dy) {
        eyeX -= 2 * zoomFactor * ratio * dx * iWidth;
        eyeY -= 2 * zoomFactor * dy * iHeight;
        recalculateView();
    }

    private void recalculateView() {
        float[] mProjectionMatrix = new float[16];
        float[] mViewMatrix = new float[16];
        Matrix.orthoM(mProjectionMatrix, 0, -zoomFactor * ratio,
                zoomFactor * ratio, zoomFactor, -zoomFactor, 3, 7);
        Matrix.setLookAtM(mViewMatrix, 0, eyeX, eyeY, 5, eyeX, eyeY, 0f,
                0f, 1.0f, 0.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);
    }

    public void setWindowData(int width, int height) {
        this.iWidth = 1f / width;
        this.iHeight = 1f / height;
        this.ratio = (float) width / height;
    }

    public float getEyeY() {
        return eyeY;
    }

    public void setEyeY(float eyeY) {
        eyeYexternal = true;
        this.eyeY = eyeY;
    }

    public float getEyeX() {
        return eyeX;
    }

    public void setEyeX(float eyeX) {
        eyeXexternal = true;
        this.eyeX = eyeX;
    }

    public float getZoomFactor() {
        return zoomFactor;
    }

    public void setZoomFactor(float zoomFactor) {
        zoomFactorExternal = true;
        this.zoomFactor = zoomFactor;
    }

    public void showLegend(Context context, final int resourceID) {
        legendContext = context;
        legendResourceID = resourceID;
    }

    public void hideLegend() {
        legend = null;
        legendContext = null;
        legendResourceID = -1;
    }
}
