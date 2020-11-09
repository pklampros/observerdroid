package net.orangevertex.observerdroid.gl.model;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.PointF;
import android.opengl.GLES20;
import android.text.InputType;
import android.util.Pair;
import android.util.SparseArray;
import android.widget.EditText;

import net.orangevertex.observerdroid.gl.drawable.GLESDynamicLine;
import net.orangevertex.observerdroid.model.*;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * An activity snapshot is a snapshot that contains observations of activities
 * (sitting, standing, walking, interacting) for a specific day/time/floor
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESActivitySnapshot extends GLESSnapshot {
    private static final float minRecordDistanceMultiplier = 0.5f;
    private static final boolean autoSwitchStateOnCollect = true;
    private final ConcurrentHashMap<Integer, GLESEntityCollection> collections;
    private final float minRecordDistance;
    private final int longTouchWaitTime = 300;
    // if long pressing on blank space (not on an existing entity) then wait some more
    private final int additionalFromBlankWaitTime = 200;
    // time it takes for the entity to be removed from collections
    // after it is made gray (milliseconds)
    private final int entityOutOfCollectionFadeTime = 5000;
    Date startDate;
    private int prevPointerCount = 0;
    private GLESDynamicLine collectionLine;
    private boolean isMoving = false;
    private PointF newEntityXY;
    private Thread longTouchThread;
    private ActiveEntity currentEntity;
    private ActiveEntity movingHovered;

    public GLESActivitySnapshot(Snapshot snapshot) {
        super(snapshot);
        collections = new ConcurrentHashMap<>();
        java.util.List<ActiveEntity> existingEntities = ActiveEntityDataSource.INSTANCE.getEntitiesForSnapshot(snapshot.getID());
        addEntities(existingEntities);
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;
        SparseArray<List<Integer>> collectionData = ActiveEntityDataSource.INSTANCE.getCollectionsForSnapshot(snapshot.getID());

        SparseArray<PersistentEntity> tempPersistentMap = new SparseArray<>();
        for (PersistentEntity e : persistentEntities) {
            tempPersistentMap.put(e.getPrimaryID(), e);
        }
        SparseArray<ActiveEntity> tempEntityMap = new SparseArray<>();
        for (ActiveEntity e : existingEntities) {
            tempEntityMap.put(e.getPrimaryID(), e);
            Integer persistentID = e.getIdInDB();
            if (null != persistentID) {
                PersistentEntity pe = tempPersistentMap.get(persistentID);
                if (null != pe) pe.setVisible(false);
            }
        }
        for (int i = 0, n = collectionData.size(); i < n; i++) {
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

    private void removeFromCollections(ActiveEntity e) {
        // remove from its collection
        int collectionID = e.getCollectionID();
        if (collectionID == -1) {
            // race condition, has already been removed never mind
            return;
        }
        GLESEntityCollection collection = collections.get(collectionID);
        if (null == collection) return;
        collection.entities.remove(e);
        ActiveEntityDataSource.INSTANCE.removeEntityFromCollection(e.getPrimaryID(), collectionID);
        e.setCollectionID(-1);
        // if this collection only contains one more entity then the whole must be deleted
        if (collection.entities.size() == 1) {
            ActiveEntity other = collection.entities.get(0);
            ActiveEntityDataSource.INSTANCE.removeEntityFromCollection(other.getPrimaryID(), collectionID);
            other.setCollectionID(-1);
            collections.remove(collectionID);
        } else {
            collection.invalidate();
        }
    }

    private void startCollectionEntityRemoval(final ActiveEntity e) {
        e.entityOutOfCollectionFade = new Thread() {
            public void run() {
                try {
                    sleep(entityOutOfCollectionFadeTime);
                } catch (InterruptedException e) {
                    return;
                }
                removeFromCollections(e);
            }
        };
        e.entityOutOfCollectionFade.start();
    }

    private void interruptCollectionEntityRemoval(final ActiveEntity e) {
        if (null != e.entityOutOfCollectionFade && e.entityOutOfCollectionFade.isAlive()) {
            e.entityOutOfCollectionFade.interrupt();
        }
    }

    private void setNextEntityState(ActiveEntity e) {
        interruptCollectionEntityRemoval(e);
        e.setNextState();
        if (e.notCollectable() && e.getCollectionID() != -1) {
            startCollectionEntityRemoval(e);
        }
        e.updateInDB();
    }

    private ActiveEntity createFromPersistent(PersistentEntity pe, boolean prevState) {
        ActiveEntityType defaultEntityType = Observation.INSTANCE.getActiveEntityTypeFromID(
                pe.getTypeID());
        Pair<Integer, ActiveEntityTypeState> newState = defaultEntityType.getDefaultState();
        if (prevState) newState = defaultEntityType.getPrevState(newState.first);
        ActiveEntity newEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(pe.getPrimaryID(),
                pe.getX(), pe.getY(),
                pe.getTypeID(), newState.second.getID(),
                0, -1, 0, getSnapshot().getID(),
                getSnapshot().getSpace().getID());
        addEntity(newEntity);
        pe.setVisible(false);
        return newEntity;
    }

    private void collect(ActiveEntity entity1, ActiveEntity entity2) {
        if (entity1 instanceof PersistentEntity) {
            entity1 = createFromPersistent((PersistentEntity) entity1, false);
        }
        if (entity2 instanceof PersistentEntity) {
            entity2 = createFromPersistent((PersistentEntity) entity2, false);
        }
        int collectionID1 = entity1.getCollectionID();
        int collectionID2 = entity2.getCollectionID();
        //noinspection StatementWithEmptyBody
        if ((collectionID1 != -1 && collectionID1 == collectionID2) ||
                !autoSwitchStateOnCollect && (entity1.notCollectable() || entity2.notCollectable())) {
            // do nothing
        } else if (collectionID1 != -1 && collectionID2 != -1) {
            GLESEntityCollection collection1 = collections.get(collectionID1);
            GLESEntityCollection collection2 = collections.get(collectionID2);
            if (null == collection1 || null == collection2) return;
            List<ActiveEntity> toMove = collection2.entities;
            ActiveEntityDataSource.INSTANCE.addToCollection(collectionID1, toMove, true);
            ActiveEntityDataSource.INSTANCE.removeCollection(collectionID2);
            collection1.entities.addAll(toMove);
            for (ActiveEntity e : toMove) {
                if (e.notCollectable()) {
                    e.setToDefaultCollectionState();
                }
                e.setCollectionID(collectionID1);
            }
            collection1.invalidate();
            collections.remove(collectionID2);
        } else if (collectionID1 != -1) { // assumes collectionID2 == -1
            if (entity2.notCollectable()) {
                entity2.setToDefaultCollectionState();
            }
            GLESEntityCollection collection = collections.get(collectionID1);
            if (null != collection)
                addToCollection(collection, entity2, false);
        } else if (collectionID2 != -1) { // assumes collectionID1 == -1
            if (entity1.notCollectable()) {
                entity1.setToDefaultCollectionState();
            }
            GLESEntityCollection collection = collections.get(collectionID2);
            if (null != collection)
                addToCollection(collection, entity1, false);
        } else {
            List<ActiveEntity> newEntities = new ArrayList<>(Arrays.asList(entity1, entity2));
            for (ActiveEntity e : newEntities) {
                if (e.notCollectable()) {
                    e.setToDefaultCollectionState();
                }
            }
            int newCollectionID = ActiveEntityDataSource.INSTANCE.createCollection(getSnapshot().getID(), newEntities);
            createCollection(newCollectionID, newEntities);
        }
    }

    private void addToCollection(GLESEntityCollection collection, ActiveEntity entity, boolean removeFromExisting) {
        int collectionID = collection.getID();
        ActiveEntityDataSource.INSTANCE.addToCollection(collectionID, new ArrayList<>(Collections.singletonList(entity)),
                removeFromExisting);
        collection.entities.add(entity);
        entity.setCollectionID(collectionID);
        collection.invalidate();
    }

    private void createCollection(int id, List<ActiveEntity> entities) {
        for (ActiveEntity e : entities) {
            e.setCollectionID(id);
        }
        collections.put(id, new GLESEntityCollection(id, entities));
    }

    private void showActiveEntityHUD(float x, float y) {
        activeEntityHUD.setLocation(x, y);
        activeEntityHUD.setShow(true);
    }

    private double dist(float x1, float y1, float x2, float y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    @Override
    public boolean actionMove(float x, float y) {
        if (null != longTouchThread && null != newEntityXY &&
                Math.sqrt(Math.pow(x - newEntityXY.x, 2) + Math.pow(y - newEntityXY.y, 2))
                        > ActiveEntity.activeEntityRadius) {
            longTouchThread.interrupt();
        }
        setMovingHovered(null);
        isMoving = false;
        if (null != getTapped() && dist(getTapped().getX(), getTapped().getY(), x, y) > ActiveEntity.activeEntityRadius) {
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
        if (null != this.hudEntity) {
//            this.hudEntity
        }
        if (null != getTapped()) {
            if (null != movingHovered) {
                collect(getTapped(), movingHovered);
            } else if (getEntityAt(x, y) == getTapped()) {
                setNextEntityState(getTapped());
            }
        }
        unsetTapped();
        movingHovered = null;
        isMoving = false;
        return true;
    }

//    ActiveEntity getEntityHUDAt(float x, float y) {
//        ActiveEntity requestedEntity = null;
//        for (ActiveEntity ae : getEntities()) {
//            if (ae.isHUDVisible) {
//                float hudMultiplier = 5f;
//                if (ae.getX() - ActiveEntity.activeEntityRadius * hudMultiplier < x
//                        && x < ae.getX() + ActiveEntity.activeEntityRadius * hudMultiplier
//                        && ae.getY() - ActiveEntity.activeEntityRadius * hudMultiplier < y
//                        && y < ae.getY() + ActiveEntity.activeEntityRadius * hudMultiplier) {
//                    requestedEntity = ae;
//                    break;
//                }
//            }
//        }
//        return requestedEntity;
//    }

    private void setActivityComment(final ActiveEntity e) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Notes");

        // Set up the input
        final EditText input = new EditText(context);
        String entityComment = e.getComment();
        if (null != entityComment)
            input.setText(entityComment);

        // Specify the type of input expected;
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        // Set up the buttons
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                e.setComment(input.getText().toString());
                e.updateInDB();;
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    @Override
    public boolean actionDown(final float x, final float y, int pointerCount) {
        if (null != this.hudEntity) {
            float ahm = ActiveEntity.activeEntityRadius * 5f;
            float ai1 = ActiveEntity.activeEntityRadius * 1.5f;
            float am3 = ActiveEntity.activeEntityRadius * 3f;
            if (this.hudEntity.getX() - ahm < x
                    && x < this.hudEntity.getX() + ahm
                    && this.hudEntity.getY() - ahm < y
                    && y < this.hudEntity.getY() + ahm) {
                // clicked within HUD
                if (this.hudEntity.getX() - am3 - ai1 < x
                        && x < this.hudEntity.getX() - am3 + ai1
                        && this.hudEntity.getY() - ai1 < y
                        && y < this.hudEntity.getY() + ai1) {
                    // clicked on item 1
                    this.hudEntity.setFlagBit(this.hudEntity.getFlagBit() == 1 ? 0 : 1);
                    this.hudEntity.updateInDB();
                } else if (this.hudEntity.getX() - ai1 < x
                        && x < this.hudEntity.getX() + ai1
                        && this.hudEntity.getY() - am3 - ai1 < y
                        && y < this.hudEntity.getY() - am3 + ai1) {
                    // clicked on item 2
                    setActivityComment(this.hudEntity);
                }
            } else {
                this.hudEntity = null;
                activeEntityHUD.setShow(false);
            }
            return false;
        }
        activeEntityHUD.setShow(false);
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
                        sleep(longTouchWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    if (null != getTapped()) {
                        if (getTapped() != null) {
                            currentEntity = getTapped();
                            showActiveEntityHUD(currentEntity.getX(), currentEntity.getY());
                            currentEntity.isHUDVisible = true;
                            hudEntity = currentEntity;
                            unsetTapped();
                        }
                        newEntityXY = null;
                        return;
                    }
                    try {
                        sleep(additionalFromBlankWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    ActiveEntityType defaultEntityType = Observation.INSTANCE.getActiveEntityTypeFromID(
                            Observation.INSTANCE.getDefaultActiveEntityType());
                    currentEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(null, x, y,
                            defaultEntityType.getID(), defaultEntityType.getDefaultState().second.getID(),
                            0, -1, 0, getSnapshot().getID(),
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

    @Override
    public void preDrawGLCompute() {
        for (GLESEntityCollection collection : collections.values()) {
            collection.preDrawGLCompute();
        }
        collectionLine.preDrawGLCompute();
    }

    @Override
    public void draw(float[] mMVPMatrix) {
        super.draw(mMVPMatrix);
        if (null != movingHovered) {
            lowPolyTorus.draw(mMVPMatrix, new float[]{movingHovered.getX(), movingHovered.getY()}, movingHovered.getColour());
        }
        for (GLESEntityCollection collection : collections.values()) {
            collection.draw(mMVPMatrix);
        }
        if (isMoving) {
            collectionLine.draw(mMVPMatrix);
        }
    }

    @Override
    public void setTapped(ActiveEntity tapped) {
        if (tapped instanceof PersistentEntity) {
            this.tapped = createFromPersistent((PersistentEntity) tapped, true);
            return;
        }
        this.tapped = tapped;
    }
}
