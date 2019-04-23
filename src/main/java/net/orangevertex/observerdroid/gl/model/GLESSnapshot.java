package net.orangevertex.observerdroid.gl.model;

import android.app.Activity;
import android.graphics.RectF;
import android.opengl.GLES20;
import net.orangevertex.observerdroid.gl.drawable.GLESDynamicLine;
import net.orangevertex.observerdroid.gl.drawable.GLESLowPolyDisk;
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
    private final Snapshot snapshot;
    private final List<ActiveEntity> entities;
    private final List<PersistentEntity> persistentEntities;
    GLESLowPolyDisk lowPolyDisk;
    GLESLowPolyTorus lowPolyTorus;
    private GLESMultiLine spaceLines;
    private ActiveEntity tapped;
    private RectF boundingBox;

    public GLESSnapshot(Snapshot snapshot) {
        this.snapshot = snapshot;
        entities = new CopyOnWriteArrayList<>();
        persistentEntities = snapshot.getSpace().getPersistentEntitiesFromDB();
    }

    public void initGL() {
        activeEntityHUD.initGL();
        boundingBox = snapshot.getSpace().getBoundingBoxFromDB();
        spaceLines = new GLESMultiLine(snapshot.getSpace().getLineCoordsFromDB(), GLES20.GL_LINES);
        lowPolyDisk = new GLESLowPolyDisk(ActiveEntity.activeEntityRadius);
        lowPolyTorus = new GLESLowPolyTorus(ActiveEntity.activeEntityRadius * 1.5f,
                ActiveEntity.activeEntityRadius * .75f);
    }

    public Snapshot getSnapshot() {
        return snapshot;
    }

    protected void addEntities(List<? extends ActiveEntity> newEntities) {
        entities.addAll(newEntities);
    }

    protected void addEntity(ActiveEntity newEntity) {
        entities.add(newEntity);
    }

    protected List<ActiveEntity> getEntities() {
        return entities;
    }

    public PersistentEntity getPersistentEntityAt(float x, float y) {
        PersistentEntity requestedEntity = null;
        for (PersistentEntity ae : persistentEntities) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }

    public ActiveEntity getEntityAt(float x, float y) {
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

    public void draw(float[] mMVPMatrix) {
        spaceLines.draw(mMVPMatrix);

        for (PersistentEntity persistentEntity : persistentEntities) {
            lowPolyDisk.draw(mMVPMatrix, new float[]{persistentEntity.getX(), persistentEntity.getY()});
            if (tapped == persistentEntity) {
                lowPolyTorus.draw(mMVPMatrix, new float[]{persistentEntity.getX(), persistentEntity.getY()});
            }
        }
        for (ActiveEntity entity : entities) {
            if (entity instanceof Trace && ((Trace) entity).life == 0) continue;
            lowPolyDisk.draw(mMVPMatrix, new float[]{entity.getX(), entity.getY()}, entity.getColour());
            if (tapped == entity) {
                lowPolyTorus.draw(mMVPMatrix, new float[]{entity.getX(), entity.getY()}, entity.getColour());
            }
        }
        activeEntityHUD.draw(mMVPMatrix);
    }

    public void unsetTapped() {
        if (null != getTapped()) {
            this.tapped = null;
        }
    }

    public ActiveEntity getTapped() {
        return tapped;
    }

    public void setTapped(ActiveEntity tapped) {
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
