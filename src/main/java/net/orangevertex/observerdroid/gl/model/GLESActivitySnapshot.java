package net.orangevertex.observerdroid.gl.model;


import android.graphics.PointF;
import android.opengl.GLES20;
import android.util.SparseArray;
import net.orangevertex.observerdroid.gl.drawable.GLESDynamicLine;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.ActiveEntityType;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

import java.util.*;

/**
 * An activity snapshot is a snapshot that contains observations of activities (sitting, standing, walking, interacting) for a specific day/time/floor
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESActivitySnapshot extends GLESSnapshot {
    private static final float minRecordDistanceMultiplier = 0.5f;
    private final SparseArray<List<ActiveEntity>> interactions;
    private final float minRecordDistance;
    private final int longTouchWaitTime = 300;
    // if long pressing on blank space (not on an existing entity) then wait some more
    private final int additionalFromBlankWaitTime = 200;
    Date startDate;
    int prevPointerCount = 0;
    GLESDynamicLine collectionLine;
    boolean isMoving = false;
    private PointF newEntityXY;
    private Thread longTouchThread;
    private ActiveEntity currentEntity;
    private ActiveEntity movingHovered;

    public GLESActivitySnapshot(Snapshot snapshot) {
        super(snapshot);
        interactions = new SparseArray<>();
        java.util.List<ActiveEntity> existingEntities = ActiveEntityDataSource.INSTANCE.getEntitiesForSnapshot(snapshot.getID());
        addEntities(existingEntities);
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;
    }

    public void initGL() {
        super.initGL();
        collectionLine = new GLESDynamicLine(new float[]{1, 1, 0, 0}, GLES20.GL_LINES);
    }

    ActiveEntity addEntity(Integer id, float x, float y, int state, ActiveEntityType type) {
        ActiveEntity activeEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(id, x, y, type.getID(), state, 0, -1, 0, getSnapshot().getID(),
                getSnapshot().getSpace().getID());
        super.addEntity(activeEntity);
        return activeEntity;
    }

    void setNextEntityState(ActiveEntity e) {
        e.setNextState();
    }

    void addInteraction(int id, List<ActiveEntity> interaction) {
        interactions.put(id, interaction);
    }

    void removeInteraction(int id) {
        interactions.remove(id);
    }

    SparseArray<List<ActiveEntity>> getInteractions() {
        return interactions;
    }

    void interruptLondTouchThread() {

    }

    void showActiveEntityHUD(float x, float y) {
        activeEntityHUD.setLocation(x, y);
        activeEntityHUD.setShow(true);
    }

    @Override
    public boolean actionMove(float x, float y) {
        if (null != longTouchThread && null != newEntityXY &&
                Math.sqrt(Math.pow(x - newEntityXY.x, 2) + Math.pow(y - newEntityXY.y, 2))
                        > ActiveEntity.activeEntityRadius) {
            longTouchThread.interrupt();
        }
        if (null != getTapped()) {
            collectionLine.updateLocation(new float[]{getTapped().getX(), getTapped().getY(), x, y});
            setMovingHovered(getEntityAt(x, y));
            isMoving = true;
        }
        return false;
    }

    @Override
    public boolean actionUp(float x, float y) {
        if (null != longTouchThread) {
            longTouchThread.interrupt();
        }
        if (null != getTapped()) {
            if (null != movingHovered) {
                // make interaction
            } else if (getEntityAt(x, y) == getTapped()) {
                getTapped().setNextState();
            }
        }
        unsetTapped();
        movingHovered = null;
        isMoving = false;
        return true;
    }

    @Override
    public boolean actionDown(final float x, final float y, int pointerCount) {
        setTapped(getEntityAt(x, y));
        if (null != getTapped() && getTapped() instanceof ActiveEntity) {
            System.err.println(getTapped().getIdInDB());
        }
        newEntityXY = new PointF(x, y);
        if (null != longTouchThread && longTouchThread.isAlive()) {
            if (pointerCount == 2 && prevPointerCount == 1) {
                longTouchThread.interrupt();
                currentEntity = null;
            }
        } else if (pointerCount == 1) {
            longTouchThread = new Thread() {
                public void run() {
                    try {
                        this.sleep(longTouchWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    if (null != getTapped()) {
                        if (getTapped() instanceof ActiveEntity) {
                            currentEntity = (ActiveEntity) getTapped();
                            showActiveEntityHUD(currentEntity.getX(), currentEntity.getY());
                            unsetTapped();
                        }
                        newEntityXY = null;
                        return;
                    }
                    try {
                        this.sleep(additionalFromBlankWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    currentEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(null, x, y, 0,
                            0, 0, -1, 0, getSnapshot().getID(),
                            getSnapshot().getSpace().getID());
                    unsetTapped();
                    addEntity(currentEntity);
                    newEntityXY = null;
                }
            };
            longTouchThread.start();
        }
        prevPointerCount = pointerCount;
        return true;
    }

    private void setMovingHovered(ActiveEntity movingHovered) {
        this.movingHovered = movingHovered;
    }

    public void draw(float[] mMVPMatrix) {
        super.draw(mMVPMatrix);
        if (null != movingHovered) {
            lowPolyTorus.draw(mMVPMatrix, new float[]{movingHovered.getX(), movingHovered.getY()}, movingHovered.getColour());
        }
        if (isMoving) {
            collectionLine.draw(mMVPMatrix);
        }
    }
}
