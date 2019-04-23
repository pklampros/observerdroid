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
    private final SparseArray<GLESEntityCollection> collections;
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
        collections = new SparseArray<>();
        java.util.List<ActiveEntity> existingEntities = ActiveEntityDataSource.INSTANCE.getEntitiesForSnapshot(snapshot.getID());
        addEntities(existingEntities);
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;
        SparseArray<List<Integer>> collectionData = ActiveEntityDataSource.INSTANCE.getCollectionsForSnapshot(snapshot.getID());

        SparseArray<ActiveEntity> tempEntityMap = new SparseArray<>();
        for (ActiveEntity e : existingEntities) {
            tempEntityMap.put(e.getPrimaryID(), e);
        }
        for (int i = 0, nsize = collectionData.size(); i < nsize; i++) {
            int collectionID = collectionData.keyAt(i);
            List<Integer> entityIDs = collectionData.valueAt(i);
            List<ActiveEntity> entities = new ArrayList<>(entityIDs.size());
            for (Integer entityID : entityIDs) {
                entities.add(tempEntityMap.get(entityID));
            }
            createCollection(collectionID, entities);
        }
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

    void collect(ActiveEntity entity1, ActiveEntity entity2) {
        int collection1 = entity1.getCollectionID();
        int collection2 = entity2.getCollectionID();
        if (collection1 != -1 && collection2 != -1) {
            // join collections
        } else if (collection1 != -1 && collection2 == -1) {
            addToCollection(collections.get(collection1), entity2);
        } else if (collection1 == -1 && collection2 != -1) {
            addToCollection(collections.get(collection2), entity1);
        } else {
            List<ActiveEntity> newEntities = new ArrayList<>(Arrays.asList(entity1, entity2));
            int newCollectionID = ActiveEntityDataSource.INSTANCE.createCollection(getSnapshot().getID(), newEntities);
            createCollection(newCollectionID, newEntities);
        }
    }

    private void addToCollection(GLESEntityCollection collection, ActiveEntity entity) {
        int collectionID = collection.getID();
        ActiveEntityDataSource.INSTANCE.addToCollection(collectionID, new ArrayList<>(Arrays.asList(entity)));
        collection.entities.add(entity);
        entity.setCollectionID(collectionID);
        collection.invalidate();
    }

    void createCollection(int id, List<ActiveEntity> entities) {
        for (ActiveEntity e : entities) {
            e.setCollectionID(id);
        }
        collections.put(id, new GLESEntityCollection(id, entities));
    }

    void removeInteraction(int id) {
        collections.remove(id);
    }

    SparseArray<GLESEntityCollection> getCollections() {
        return collections;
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
                collect(getTapped(), movingHovered);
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
        for (int i = 0, nsize = collections.size(); i < nsize; i++) {
            collections.valueAt(i).draw(mMVPMatrix);
        }
        if (isMoving) {
            collectionLine.draw(mMVPMatrix);
        }
    }
}
