package net.orangevertex.observerdroid;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.MovableEntity;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.TraceSnapshot;

/**
 * Provides an OpenGL ES view to render a scene on
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESSurfaceView extends GLSurfaceView {

    private final GLESRenderer mRenderer;
    private final int newMovableEntityWaitTime = 300;
    private Thread newMoveableEntityThread;
    private float mPreviousX;
    private float mPreviousY;
    private float mPrevious2PointerDistance;
    private int prevPointerCount;
    private Snapshot snapshot;

    GLESSurfaceView(Context context, Snapshot snapshot) {
        super(context);
        setEGLContextClientVersion(2);
        mRenderer = new GLESRenderer(snapshot);
        setRenderer(mRenderer);
        this.requestFocus();
        this.setFocusableInTouchMode(true);
        this.snapshot = snapshot;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int pointerCount = e.getPointerCount();
        if (null != newMoveableEntityThread) newMoveableEntityThread.interrupt();
        switch (e.getAction()) {
            case MotionEvent.ACTION_MOVE:
                if (pointerCount == 1) {
                    float x = e.getX();
                    float y = e.getY();
                    if (prevPointerCount != 1) {
                        mPreviousX = x;
                        mPreviousY = y;
                    }
                    float dx = x - mPreviousX;
                    float dy = y - mPreviousY;
                    if (!snapshot.actionMove(mRenderer.getOrthographicTouch(x, y))) {
                        mRenderer.panBy(dx, dy);
                    }
                    mPreviousX = x;
                    mPreviousY = y;
                } else if (pointerCount == 2) {
                    float x1 = e.getX(0);
                    float y1 = e.getY(0);
                    float x2 = e.getX(1);
                    float y2 = e.getY(1);
                    float dist = (float) Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
                    if (prevPointerCount != 2) mPrevious2PointerDistance = dist;
                    mRenderer.zoomBy(mPrevious2PointerDistance / dist);
                    mPrevious2PointerDistance = dist;
                }
                prevPointerCount = pointerCount;
                break;
            case MotionEvent.ACTION_UP:
                prevPointerCount = 0;
                snapshot.actionUp();
                break;
            case MotionEvent.ACTION_DOWN:
                if (pointerCount == 1) {
                    float x = e.getX();
                    float y = e.getY();
                    final float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                    mRenderer.mouseX = worldXY[0];
                    mRenderer.mouseY = worldXY[1];
                    ActiveEntity tapped = snapshot.getEntityAt(worldXY[0], worldXY[1]);
                    System.out.println(tapped);
                    if (null != tapped) {
                        final float[] newEntityPosition = worldXY.clone();
                        if (snapshot instanceof TraceSnapshot) {
                            newMoveableEntityThread = new Thread() {
                                public void run() {
                                    try {
                                        this.sleep(newMovableEntityWaitTime);
                                    } catch (InterruptedException e) {
                                        return;
                                    }
                                    if (Math.sqrt(Math.pow(worldXY[0] - newEntityPosition[0], 2) + Math.pow(worldXY[1] - newEntityPosition[1], 2))
                                            < ActiveEntity.activeEntityRadius * 2000) {
                                        ((TraceSnapshot) snapshot).createNewMovableEntityAt(newEntityPosition[0], newEntityPosition[1]);
                                    }
                                }
                            };
                            newMoveableEntityThread.start();
                        }
                    }
                }
                break;
        }
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent e) {

        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_DOWN:
                mRenderer.zoomBy(2f);
                break;
            case KeyEvent.KEYCODE_DPAD_UP:
                mRenderer.zoomBy(0.5f);
                break;
        }
        return true;
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (0 != (event.getSource() & InputDevice.SOURCE_CLASS_POINTER)) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_SCROLL:
                    if (event.getAxisValue(MotionEvent.AXIS_VSCROLL) < 0.0f)
                        mRenderer.zoomBy(2f);
                    else
                        mRenderer.zoomBy(0.5f);
                    return true;
            }
        }
        return super.onGenericMotionEvent(event);
    }
}