package net.orangevertex.observerdroid.gl.model;

import android.app.Activity;
import android.content.Context;
import android.graphics.RectF;
import android.opengl.GLES20;

import net.orangevertex.observerdroid.gl.drawable.GLESDisk;
import net.orangevertex.observerdroid.gl.drawable.GLESLowPolyTorus;
import net.orangevertex.observerdroid.gl.drawable.GLESMultiLine;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.PersistentEntity;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Trace;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Created by Petros Koutsolampros on 20/07/2017.
 * This class is intended as a wrapper to hold stuff from the snapshots
 * when they are visible that are heavy to hold in the model
 */
public class GLESSnapshot {
    final GLESActiveEntityHUD activeEntityHUD = new GLESActiveEntityHUD();
    final List<PersistentEntity> persistentEntities;
    private final Snapshot snapshot;
    private final List<ActiveEntity> entities;
    ActiveEntity tapped;
    GLESLowPolyTorus lowPolyTorus;
    ActiveEntity hudEntity;
    Context context;
    private GLESDisk lowPolyDisk;
    private GLESMultiLine spaceLines;
    private RectF boundingBox;

    GLESSnapshot(Snapshot snapshot) {
        this.snapshot = snapshot;
        entities = new CopyOnWriteArrayList<>();
        persistentEntities = snapshot.getSpace().getPersistentEntitiesFromDB();
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void initGL() {
        activeEntityHUD.initGL();
        boundingBox = snapshot.getSpace().getBoundingBoxFromDB();
        spaceLines = new GLESMultiLine(snapshot.getSpace().getLineCoordsFromDB(), GLES20.GL_LINES);
        lowPolyDisk = new GLESDisk(ActiveEntity.activeEntityRadius, 12);
        lowPolyTorus = new GLESLowPolyTorus(ActiveEntity.activeEntityRadius * 1.5f,
                ActiveEntity.activeEntityRadius * .75f);
    }

    public Snapshot getSnapshot() {
        return snapshot;
    }

    void addEntities(List<? extends ActiveEntity> newEntities) {
        entities.addAll(newEntities);
    }

    void addEntity(ActiveEntity newEntity) {
        entities.add(newEntity);
    }

    List<ActiveEntity> getEntities() {
        return entities;
    }

    private PersistentEntity getPersistentEntityAt(float x, float y) {
        PersistentEntity requestedEntity = null;
        for (PersistentEntity ae : persistentEntities) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }

    ActiveEntity getEntityAt(float x, float y) {
        ActiveEntity requestedEntity = getPersistentEntityAt(x, y);
        for (ActiveEntity ae : entities) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }

    public boolean actionUp(float x, float y) {
        return false;
    }

    public boolean actionMove(float x, float y) {
        return false;
    }

    public boolean actionDown(float x, float y, int pointerCount) {
        return false;
    }

    public void preDrawGLCompute() {
    }

    public void draw(float[] mMVPMatrix) {
        preDrawGLCompute();
        spaceLines.draw(mMVPMatrix);

        for (PersistentEntity persistentEntity : persistentEntities) {
            if (persistentEntity.isVisible()) {
                lowPolyDisk.draw(mMVPMatrix, new float[]{persistentEntity.getX(), persistentEntity.getY()},
                        persistentEntity.getColour());
            }
        }
        for (ActiveEntity entity : entities) {
            if (entity instanceof Trace && ((Trace) entity).life == 0) continue;
            lowPolyDisk.draw(mMVPMatrix, new float[]{entity.getX(), entity.getY()}, entity.getColour());
            if (tapped == entity) {
                lowPolyTorus.draw(mMVPMatrix, new float[]{entity.getX(), entity.getY()}, entity.getColour());
            }
        }
    }

    public boolean hasOverlay() {
        return (null != activeEntityHUD && activeEntityHUD.getShow());
    }

    // these are drawn on top of the overlay
    public void drawOverlay(float[] mMVPMatrix) {
        if (hasOverlay()) {
            activeEntityHUD.draw(mMVPMatrix, this.hudEntity);
            lowPolyDisk.draw(mMVPMatrix, new float[]{this.hudEntity.getX(), this.hudEntity.getY()},
                    this.hudEntity.getColour());
        }
    }

    void unsetTapped() {
        if (null != getTapped()) {
            this.tapped = null;
        }
    }

    ActiveEntity getTapped() {
        return tapped;
    }

    void setTapped(ActiveEntity tapped) {
        this.tapped = tapped;
    }

    public RectF getBoundingBox() {
        return boundingBox;
    }

    public void parentFragmentPaused(Activity activity) {
    }

    public void parentFragmentResumed(Activity activity) {
    }
}
