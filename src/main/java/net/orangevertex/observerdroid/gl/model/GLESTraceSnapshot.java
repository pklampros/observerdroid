package net.orangevertex.observerdroid.gl.model;

import android.graphics.PointF;
import net.orangevertex.observerdroid.gl.drawable.GLESUpdatableLinestrip;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Trace;
import net.orangevertex.observerdroid.model.datasource.TraceDataSource;

import java.util.HashMap;
import java.util.Map;

/**
 * A trace snapshot is a snapshot that contains a set of traces for a specific day/time/floor
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class GLESTraceSnapshot extends GLESSnapshot {

    private static final float minRecordDistanceMultiplier = 0.5f;
    private final float minRecordDistance;
    private final int newMovableEntityWaitTime = 300;
    // if long pressing on blank space (not on an existing entity) then wait some more
    private final int additionalFromBlankWaitTime = 200;
    private final Map<Trace, GLESUpdatableLinestrip> movableEntityPaths = new HashMap<>();
    public boolean coordsInvalid;
    int prevPointerCount = 0;
    private Trace currentPathEntity;
    private Thread newMovableEntityThread;
    private PointF newEntityXY;


    public GLESTraceSnapshot(Snapshot snapshot) {
        super(snapshot);
        java.util.List<Trace> existingTraces = TraceDataSource.INSTANCE.getTracesForSnapshot(snapshot.getID());
        addEntities(existingTraces);
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;
    }

    @Override
    public boolean actionUp() {
        if (null != newMovableEntityThread) newMovableEntityThread.interrupt();
        currentPathEntity = null;
        return true;
    }

    @Override
    public boolean actionMove(float x, float y) {
        if (null != newMovableEntityThread && null != newEntityXY &&
                Math.sqrt(Math.pow(x - newEntityXY.x, 2) + Math.pow(y - newEntityXY.y, 2))
                        > ActiveEntity.activeEntityRadius
                ) newMovableEntityThread.interrupt();
        if (null != currentPathEntity) {
            if (Math.sqrt(Math.pow(x - currentPathEntity.getX(), 2) + Math.pow(y - currentPathEntity.getY(), 2)) > minRecordDistance) {
                currentPathEntity.setX(x);
                currentPathEntity.setY(y);
                currentPathEntity.addToPathAndDB(x, y);
            }
            coordsInvalid = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean actionDown(final float x, final float y, int pointerCount) {
        final ActiveEntity tapped = getEntityAt(x, y);
        newEntityXY = new PointF(x, y);
        System.err.print((null != newMovableEntityThread) + " " + (null != newMovableEntityThread && newMovableEntityThread.isAlive()) + " " + (pointerCount == 2) + " " + (prevPointerCount == 1));
        if (null != newMovableEntityThread && newMovableEntityThread.isAlive()) {
            if (pointerCount == 2 && prevPointerCount == 1) {
                newMovableEntityThread.interrupt();
                currentPathEntity = null;
            }
        } else if (pointerCount == 1) {
            newMovableEntityThread = new Thread() {
                public void run() {
                    try {
                        this.sleep(newMovableEntityWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    if (null != tapped) {
                        if (tapped instanceof Trace) {
                            currentPathEntity = (Trace) tapped;
                        } else {
                            currentPathEntity = TraceDataSource.INSTANCE.createTrace(tapped.getX(), tapped.getY(), 0, getSnapshot().getID());
                            addEntity(currentPathEntity);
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
                    currentPathEntity = TraceDataSource.INSTANCE.createTrace(x, y, 0, getSnapshot().getID());
                    addEntity(currentPathEntity);
                    newEntityXY = null;
                }
            };
            newMovableEntityThread.start();
        }
        prevPointerCount = pointerCount;
        return true;
    }

    @Override
    public void draw(float[] mMVPMatrix) {
        super.draw(mMVPMatrix);
        for (ActiveEntity entity : getEntities()) {
            Trace trace = (Trace) entity;
            if (!trace.isPathValid()) continue;
            GLESUpdatableLinestrip lineStrip = movableEntityPaths.get(trace);
            if (null == lineStrip) {
                lineStrip = new GLESUpdatableLinestrip(trace.getPathAsFloatArray());
                movableEntityPaths.put(trace, lineStrip);
            } else if (trace.hasChanged())
                lineStrip.updateCoords(trace.getPathAsFloatArray());
            lineStrip.draw(mMVPMatrix, trace.colour);
        }
    }
}
