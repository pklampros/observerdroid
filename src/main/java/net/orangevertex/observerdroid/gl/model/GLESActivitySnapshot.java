package net.orangevertex.observerdroid.gl.model;


import android.graphics.PointF;
import android.util.SparseArray;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;
import net.orangevertex.observerdroid.model.datasource.SnapshotDataSource;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * An activity snapshot is a snapshot that contains observations of activities (sitting, standing, walking, interacting) for a specific day/time/floor
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESActivitySnapshot extends GLESSnapshot {
    private static final float minRecordDistanceMultiplier = 0.5f;
    private final SparseArray<List<ActiveEntity>> interactions;
    private final float minRecordDistance;
    private final int newMovableEntityWaitTime = 300;
    // if long pressing on blank space (not on an existing entity) then wait some more
    private final int additionalFromBlankWaitTime = 200;
    Date startDate;
    int prevPointerCount = 0;
    private PointF newEntityXY;
    private Thread newEntityThread;
    private ActiveEntity currentEntity;

    public GLESActivitySnapshot(Snapshot snapshot) {
        super(snapshot);
        interactions = new SparseArray<>();
        java.util.List<ActiveEntity> existingEntities = ActiveEntityDataSource.INSTANCE.getEntitiesForSnapshot(snapshot.getID());
        addEntities(existingEntities);
        System.err.println("Found: " + existingEntities.size() + " entities");
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;
    }

    ActiveEntity addEntity(Integer id, float x, float y, int state, ActiveEntity.Type type) {
        ActiveEntity activeEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(id, x, y, type.getID(), state, 0, -1, 0, getSnapshot().getID(),
                getSnapshot().getSpace().getID());
        super.addEntity(activeEntity);
        return activeEntity;
    }

    void setNextEntityState(ActiveEntity e) {
        setState(e, e.getNextState());
    }

    private void setState(ActiveEntity e, int newState) {
        e.setStateTo(newState);
        ActiveEntityDataSource.INSTANCE.updateEntity(e);
        if (e.getState() == 0) {
            for (int i = 0; i < interactions.size(); i++) {
                int key = interactions.keyAt(i);
                List<ActiveEntity> interaction = interactions.get(key);
                if (interaction.contains(e)) {
                    interaction.remove(e);
                    ActiveEntityDataSource.INSTANCE.updateEntityInteraction(e.getPrimaryIDAsStringArray(), -1);
                    if (interaction.size() == 1) {
                        ActiveEntityDataSource.INSTANCE.updateEntityInteraction(interaction.get(0).getPrimaryIDAsStringArray(), -1);
                        interactions.remove(key);
                    }
                }
            }
        }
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


    @Override
    public boolean actionMove(float x, float y) {
        if (null != newEntityThread && null != newEntityXY &&
                Math.sqrt(Math.pow(x - newEntityXY.x, 2) + Math.pow(y - newEntityXY.y, 2))
                        > ActiveEntity.activeEntityRadius) {
            newEntityThread.interrupt();
        }
        return false;
    }

    @Override
    public boolean actionUp() {
        if (null != newEntityThread) {
            newEntityThread.interrupt();
        }
        return true;
    }

    @Override
    public boolean actionDown(final float x, final float y, int pointerCount) {
        setTapped(getEntityAt(x, y));
        if (null != getTapped() && getTapped() instanceof ActiveEntity) {
            unsetTapped();
        }
//        if (null != getTapped() && getTapped() instanceof Trace) {
//            getTapped().startMoving();
//        }
        newEntityXY = new PointF(x, y);
        if (null != newEntityThread && newEntityThread.isAlive()) {
            if (pointerCount == 2 && prevPointerCount == 1) {
                newEntityThread.interrupt();
                currentEntity = null;
            }
        } else if (pointerCount == 1) {
            newEntityThread = new Thread() {
                public void run() {
                    try {
                        this.sleep(newMovableEntityWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
//                    if (null != getTapped()) {
//                        if (getTapped() instanceof Trace) {
//                            currentPathEntity = (Trace) getTapped();
//                            unsetTapped();
//                        } else {
//                            currentPathEntity = TraceDataSource.INSTANCE.createTrace(getTapped().getX(), getTapped().getY(), 0, getSnapshot().getID());
//                            unsetTapped();
//                            addEntity(currentPathEntity);
//                        }
//                        newEntityXY = null;
//                        return;
//                    }
                    try {
                        this.sleep(additionalFromBlankWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    currentEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(null, x, y, 0,
                            0, 0, -1, 0, getSnapshot().getID(),
                            getSnapshot().getSpace().getID());
//                    currentEntity.startLife = fadeLife;
//                    currentEntity.startMoving();

                    addEntity(currentEntity);
                    newEntityXY = null;
                }
            };
            newEntityThread.start();
        }
        prevPointerCount = pointerCount;
        return true;
    }
}
