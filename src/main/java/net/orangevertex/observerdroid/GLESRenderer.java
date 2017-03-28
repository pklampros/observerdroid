package net.orangevertex.observerdroid;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import net.orangevertex.observerdroid.model.*;
import net.orangevertex.observerdroid.model.datasource.Database;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main renderer for rendering snapshots in OpenGL
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESRenderer implements GLSurfaceView.Renderer {

    private static final float minZoomFactor = 0.1f, maxZoomFactor = 20000f;
    private final float[] mMVPMatrix = new float[16];
    private final Map<MovableEntity, GLESUpdatableLinestrip> movableEntityPaths = new HashMap<>();
    float mouseX, mouseY;
    private float eyeX = 0.0f, eyeY = 0.0f, zoomFactor = 20000;
    private float ratio, iWidth, iHeight;
    private GLESMultiLine mSquare;
    private GLESOctagon octa;
    private Snapshot snapshot;
    private List<PersistentEntity> persistentEntities;

    GLESRenderer(Snapshot snapshot) {
        this.snapshot = snapshot;
    }

    GLESRenderer() {
        // dummy constructor
    }

    static int loadShader(int type, String shaderCode) {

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
        mSquare = new GLESMultiLine(snapshot.getSpace().getLineCoords(), GLES20.GL_LINES);

        persistentEntities = snapshot.getSpace().getPersistentEntities();
        octa = new GLESOctagon();
        GLES20.glLineWidth(2);
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        for (PersistentEntity persistentEntity : persistentEntities) {
            octa.draw(mMVPMatrix, new float[]{persistentEntity.getX(), persistentEntity.getY()});
        }
        for (ActiveEntity entity : snapshot.entities) {
            octa.draw(mMVPMatrix, new float[]{entity.getX(), entity.getY()}, entity.colour);
        }
        if (snapshot instanceof TraceSnapshot) {
            TraceSnapshot traceSnapshot = (TraceSnapshot) snapshot;
            for (ActiveEntity entity : traceSnapshot.entities) {
                MovableEntity movableEntity = (MovableEntity) entity;
                if (!movableEntity.isPathValid()) continue;
                GLESUpdatableLinestrip lineStrip = movableEntityPaths.get(movableEntity);
                if (null == lineStrip) {
                    lineStrip = new GLESUpdatableLinestrip(movableEntity.getPathAsFloatArray());
                    movableEntityPaths.put(movableEntity, lineStrip);
                } else if (movableEntity.hasChanged())
                    lineStrip.updateCoords(movableEntity.getPathAsFloatArray());
                lineStrip.draw(mMVPMatrix, movableEntity.colour);
            }
        }
//        octa.draw(mMVPMatrix, new float[]{mouseX, mouseY});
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
    float[] getOrthographicTouch(float x, float y) {
        return new float[]{2 * (zoomFactor * ratio * (x * iWidth - 0.5f)) + eyeX, 2 * zoomFactor * ((y) * iHeight - 0.5f) + eyeY};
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
        Matrix.orthoM(mProjectionMatrix, 0, -zoomFactor * ratio, zoomFactor * ratio, zoomFactor, -zoomFactor, 3, 7);
        Matrix.setLookAtM(mViewMatrix, 0, eyeX, eyeY, 5, eyeX, eyeY, 0f, 0f, 1.0f, 0.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);
    }

    void setWindowData(int width, int height) {
        this.iWidth = 1f / width;
        this.iHeight = 1f / height;
        this.ratio = (float) width / height;
    }

}
