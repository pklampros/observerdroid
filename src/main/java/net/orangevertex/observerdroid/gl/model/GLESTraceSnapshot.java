package net.orangevertex.observerdroid.gl.model;

import android.app.Activity;
import android.graphics.PointF;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import net.orangevertex.observerdroid.R;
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
    private final int fadeInterval = 1000; // every how many milliseconds to reduce the "life" of a trace by one.
    private boolean coordsInvalid;
    private int prevPointerCount = 0;
    private LinearLayout seekBarOverlay;
    private SeekBar seekBar;
    private int fadeLife = 60; // The life of a trace from the moment it is not moved/tapped anymore
    private Trace currentPathEntity;
    private Thread newMovableEntityThread;
    private PointF newEntityXY;
    private Trace lastModifiedTrace;

    public GLESTraceSnapshot(Snapshot snapshot) {
        super(snapshot);
        java.util.List<Trace> existingTraces = TraceDataSource.INSTANCE.getTracesForSnapshot(snapshot.getID());
        addEntities(existingTraces);
        minRecordDistance = ActiveEntity.activeEntityRadius * ActiveEntity.getTouchFactor() * minRecordDistanceMultiplier;

    }

    public void setFadeLife(int fadeLife) {
        this.fadeLife = fadeLife;
    }

    @Override
    public boolean actionUp(float x, float y) {
        if (null != newMovableEntityThread) newMovableEntityThread.interrupt();
        lastModifiedTrace = null;
        if (null != currentPathEntity) {
            currentPathEntity.startFade(fadeInterval, fadeLife);
            lastModifiedTrace = currentPathEntity;
            currentPathEntity = null;
        } else if (null != getTapped()) {
            lastModifiedTrace = ((Trace) getTapped());
            ((Trace) getTapped()).startFade(fadeInterval, fadeLife);
        }
        if (null != lastModifiedTrace) {
            int currPathLength = lastModifiedTrace.getPathLength();
            seekBar.setEnabled(true);
            seekBar.setMax(currPathLength);
            seekBar.setProgress(currPathLength);
            seekBar.refreshDrawableState();
        } else {
            seekBar.setEnabled(false);
        }
        unsetTapped();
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
        setTapped(getEntityAt(x, y));
        if (null != getTapped() && getTapped() instanceof Trace && ((Trace) getTapped()).life == 0) {
            unsetTapped();
        }
        if (null != getTapped() && getTapped() instanceof Trace) {
            ((Trace) getTapped()).startMoving();
        }
        newEntityXY = new PointF(x, y);
        if (null != newMovableEntityThread && newMovableEntityThread.isAlive()) {
            if (pointerCount == 2 && prevPointerCount == 1) {
                newMovableEntityThread.interrupt();
                currentPathEntity = null;
            }
        } else if (pointerCount == 1) {
            newMovableEntityThread = new Thread() {
                public void run() {
                    try {
                        sleep(newMovableEntityWaitTime);
                    } catch (InterruptedException e) {
                        newEntityXY = null;
                        return;
                    }
                    if (null != getTapped()) {
                        if (getTapped() instanceof Trace) {
                            currentPathEntity = (Trace) getTapped();
                            unsetTapped();
                        } else {
                            currentPathEntity = TraceDataSource.INSTANCE.createTrace(getTapped().getX(), getTapped().getY(), 0, getSnapshot().getID());
                            unsetTapped();
                            addEntity(currentPathEntity);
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
                    currentPathEntity = TraceDataSource.INSTANCE.createTrace(x, y, 0, getSnapshot().getID());
                    currentPathEntity.startLife = fadeLife;
                    currentPathEntity.startMoving();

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
            if (!trace.isPathValid() || trace.life == 0) continue;
            GLESUpdatableLinestrip lineStrip = movableEntityPaths.get(trace);
            if (null == lineStrip) {
                lineStrip = new GLESUpdatableLinestrip(trace.getPathAsFloatArray());
                movableEntityPaths.put(trace, lineStrip);
            } else if (trace.hasChanged())
                lineStrip.updateCoords(trace.getPathAsFloatArray());
            lineStrip.draw(mMVPMatrix, trace.getColour());
        }
    }

    @Override
    public void parentFragmentPaused(Activity activity) {
        super.parentFragmentPaused(activity);
        if (null != seekBarOverlay) {
            ViewGroup vg = (ViewGroup) (activity.getWindow().getDecorView().getRootView());
            vg.removeView(seekBarOverlay);
        }
    }

    @Override
    public void parentFragmentResumed(Activity activity) {
        super.parentFragmentResumed(activity);
        seekBarOverlay = (LinearLayout) activity.getLayoutInflater().inflate(R.layout.entity_seek_bar, null);

        seekBar = (SeekBar) seekBarOverlay.findViewById(R.id.entity_seek_bar);
        seekBar.setMax(1);
        seekBar.setProgress(1);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && null != lastModifiedTrace) {
                    lastModifiedTrace.moveAtPathPoint(progress);
                }

            }
        });

        ViewGroup vg = (ViewGroup) (activity.getWindow().getDecorView().getRootView());
        vg.addView(seekBarOverlay);
    }
}
