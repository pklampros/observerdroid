package net.orangevertex.observerdroid.model;

import android.graphics.Point;
import android.graphics.PointF;
import android.util.SparseArray;
import net.orangevertex.observerdroid.model.datasource.TraceDataSource;

/**
 * An active entity that can be moved and will leave a trace
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class Trace extends ActiveEntity {
    private static final float[][] colours = new float[][]{
            new float[]{0.345f, 0.549f, 0.494f, 1f}, //	88	140	126
            new float[]{0.549f, 0.275f, 0.275f, 1f}, //	140	70	70
            new float[]{0.949f, 0.682f, 0.447f, 1f}, //	242	174	114
            new float[]{0.851f, 0.392f, 0.349f, 1f}, //	217	100	89
            new float[]{0.322f, 0.361f, 0.502f, 1f}, //	82	92	128
            new float[]{0.549f, 0.357f, 0.471f, 1f}, //	140	91	120
            new float[]{0.808f, 0.596f, 0.384f, 1f}, //	206	152	98
            new float[]{0.259f, 0.349f, 0.380f, 1f}, //	66	89	97
            new float[]{0.000f, 0.502f, 1.000f, 1f}, //	0	128	255
            new float[]{0.176f, 0.376f, 0.016f, 1f}, //	45	96	4
            new float[]{0.000f, 0.000f, 0.784f, 1f}, //	0	0	200
            new float[]{0.067f, 0.537f, 0.051f, 1f}, //	17	137	13
            new float[]{0.784f, 0.000f, 0.000f, 1f}, //	200	0	0
            new float[]{0.329f, 0.161f, 0.161f, 1f}, //	84	41	41
            new float[]{0.000f, 0.784f, 0.000f, 1f}, //	0	200	0
            new float[]{0.502f, 0.110f, 0.000f, 1f}, //	128	28	0
    };
    private float [] colour;
    private static int currCol;
    public int startLife;
    public int life;
    private SparseArray<PointF> path;
    private Thread fadeEntityThread;
    private boolean hasChanged = false;
    private int currentPathPointIdx;
    private SparseArray<PointF> stops;

    private Trace() {
        path = new SparseArray<>();
        stops = new SparseArray<>();
        colour = colours[currCol++ % colours.length].clone();
    }

    @Override
    public float[] getColour() {
        return colour;
    }

    public Trace(int ID) {
        this();
        this.setIdInDB(ID);
    }

    public static Trace createWithStartingPosition(int ID, float x, float y) {
        Trace trace = new Trace(ID);
        trace.setX(x);
        trace.setY(y);
        return trace;
    }

    public void addToPathAndDB(float x, float y) {
        if (currentPathPointIdx != path.size() - 1) {
            TraceDataSource.INSTANCE.removeTraceVerticesAbove(getIdInDB(), path.keyAt(currentPathPointIdx));
            int breakStopIdx = -1;
            for (int i = 0; i < stops.size(); i++) {
                if (stops.keyAt(i) > path.keyAt(currentPathPointIdx)) {
                    breakStopIdx = i;
                }
            }
            if (breakStopIdx != -1) {
                stops.removeAtRange(breakStopIdx, stops.size() - breakStopIdx);
            }
            path.removeAtRange(currentPathPointIdx, path.size() - currentPathPointIdx);
        }
        int vertexID = TraceDataSource.INSTANCE.addVertexToTrace(getIdInDB(), x, y);
        addToPath(vertexID, x, y);
    }

    public void addToPath(int vertexID, float x, float y) {
        path.put(vertexID, new PointF(x, y));
        hasChanged = true;
        currentPathPointIdx = path.size() - 1;
    }

    public void setPositionToLastOfPath() {
        if (path.size() == 0) return;
        PointF lastPoint = path.get(path.keyAt(path.size() - 1));
        setX(lastPoint.x);
        setY(lastPoint.y);
    }

    private void setLife(int life) {
        this.startLife = life;
        this.life = life;
        setFade();
    }

    private boolean isAlive() {
        return life > 0;
    }

    private void reduceLife() {
        // allow the colour to fade away
        life--;
        setFade();
    }

    private void setFade() {
        colour[3] = life / (float) startLife;
    }

    public void startMoving() {
        if (null != fadeEntityThread) fadeEntityThread.interrupt();
        life = startLife;
        setFade();
    }

    public void startFade(final int fadeSitTime, final int fadeSitLife) {
        final Trace trace = this;
        setLife(fadeSitLife);
        fadeEntityThread = new Thread() {
            public void run() {
                try {
                    while (trace.isAlive()) {
                        trace.reduceLife();
                        sleep(fadeSitTime);
                    }
                } catch (InterruptedException e) {
                    // return;
                }
            }
        };
        fadeEntityThread.start();
    }

    public float[] getPathAsFloatArray() {
        float[] coords = new float[path.size() * 2];
        for (int i = 0; i < path.size(); i++) {
            int key = path.keyAt(i);
            coords[i * 2] = path.get(key).x;
            coords[i * 2 + 1] = path.get(key).y;
        }
        hasChanged = false;
        return coords;
    }

    public boolean hasChanged() {
        return hasChanged;
    }

    public boolean isPathValid() {
        return null != path && path.size() > 0;
    }

    public int getPathLength() {
        return path.size();
    }

    public void setCurrentPathPointAsStop() {
        if (currentPathPointIdx < 0 || currentPathPointIdx > path.size() - 1) return;
        TraceDataSource.INSTANCE.setVertexAsStop(path.keyAt(currentPathPointIdx));
        stops.put(path.keyAt(currentPathPointIdx), path.valueAt(currentPathPointIdx));
    }

    public void moveAtPathPoint(int pathPointIdx) {
        if (pathPointIdx < 0 || pathPointIdx > path.size() - 1) return;
        currentPathPointIdx = pathPointIdx;
        PointF pathPoint = path.valueAt(pathPointIdx);
        setX(pathPoint.x);
        setY(pathPoint.y);
    }
}
