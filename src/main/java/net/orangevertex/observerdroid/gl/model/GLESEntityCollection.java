package net.orangevertex.observerdroid.gl.model;

import android.opengl.GLES20;

import net.orangevertex.observerdroid.gl.drawable.GLESMultiLine;
import net.orangevertex.observerdroid.model.ActiveEntity;

import java.util.List;

/**
 * Created by Petros Koutsolampros on 2019-04-23.
 */
class GLESEntityCollection {
    private final int ID;
    final List<ActiveEntity> entities;
    private GLESMultiLine lines;
    private boolean initialised = false;

    public GLESEntityCollection(int ID, List<ActiveEntity> entities) {
        this.entities = entities;
        this.ID = ID;
    }

    private void initGL() {
        float[] coordinates = new float[4 * (entities.size() * (entities.size() - 1) / 2)];
        int counter = 0;
        for (int i = 0; i < entities.size() - 1; i++) {
            ActiveEntity from = entities.get(i);
            for (int j = i + 1; j < entities.size(); j++) {
                ActiveEntity to = entities.get(j);
                coordinates[counter] = from.getX();
                coordinates[counter + 1] = from.getY();
                coordinates[counter + 2] = to.getX();
                coordinates[counter + 3] = to.getY();
                counter += 4;
            }
        }
        lines = new GLESMultiLine(coordinates, GLES20.GL_LINES);
        initialised = true;
    }

    public int getID() {
        return ID;
    }

    public void draw(float[] mMVPMatrix) {
        if (!initialised) return;
        lines.draw(mMVPMatrix);
    }

    public void invalidate() {
        initialised = false;
    }

    public void preDrawGLCompute() {
        if (!initialised) initGL();
    }
}
