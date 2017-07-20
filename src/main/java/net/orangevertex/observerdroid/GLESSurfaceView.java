package net.orangevertex.observerdroid;

import android.content.Context;
import android.graphics.PointF;
import android.opengl.GLSurfaceView;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import net.orangevertex.observerdroid.gl.model.GLESSnapshot;

/**
 * Provides an OpenGL ES view to render a scene on
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESSurfaceView extends GLSurfaceView {

    private final GLESRenderer mRenderer;
    private PointF prevMidPointerPos;
    private boolean were2PointersDown = false;
    private float mPrevious2PointerDistance;
    private GLESSnapshot snapshot;

    GLESSurfaceView(Context context, GLESSnapshot snapshot) {
        super(context);
        setEGLContextClientVersion(2);
        mRenderer = new GLESRenderer(snapshot);
        setRenderer(mRenderer);
        this.requestFocus();
        this.setFocusableInTouchMode(true);
        this.snapshot = snapshot;
        prevMidPointerPos = new PointF();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int pointerCount = e.getPointerCount();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                if (pointerCount == 1) {
                    float x = e.getX();
                    float y = e.getY();
                    float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                    snapshot.actionMove(worldXY[0], worldXY[1]);
                } else if (pointerCount == 2) {
                    float x1 = e.getX(0);
                    float y1 = e.getY(0);
                    float x2 = e.getX(1);
                    float y2 = e.getY(1);

                    float x = (x1 + x2) * 0.5f;
                    float y = (y1 + y2) * 0.5f;

                    float dist = (float) Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));

                    if (!were2PointersDown) {
                        mPrevious2PointerDistance = dist;
                        prevMidPointerPos.x = x;
                        prevMidPointerPos.y = y;
                    }
                    float dx = x - prevMidPointerPos.x;
                    float dy = y - prevMidPointerPos.y;
                    mRenderer.zoomBy(mPrevious2PointerDistance / dist);
                    mRenderer.panBy(dx, dy);
                    mPrevious2PointerDistance = dist;
                    prevMidPointerPos.x = x;
                    prevMidPointerPos.y = y;
                    were2PointersDown = true;
                }
                break;
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                float x = e.getX();
                float y = e.getY();
                final float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                mRenderer.mouseX = worldXY[0];
                mRenderer.mouseY = worldXY[1];
                snapshot.actionDown(worldXY[0], worldXY[1], pointerCount);
                break;
            case MotionEvent.ACTION_POINTER_UP:
                were2PointersDown = false;
                break;
            case MotionEvent.ACTION_UP:
                snapshot.actionUp();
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