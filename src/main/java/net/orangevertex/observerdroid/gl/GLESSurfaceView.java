package net.orangevertex.observerdroid.gl;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PointF;
import android.opengl.GLSurfaceView;
import android.preference.PreferenceManager;
import android.view.MotionEvent;

import net.orangevertex.observerdroid.gl.model.GLESSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides an OpenGL ES view to render a scene on
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESSurfaceView extends GLSurfaceView {

    private final GLESRenderer mRenderer;
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            mRenderer.preferencesUpdated(getContext());
        }
    };
    private final boolean ignoreFingerTouch = false;
    private final PointF prevMidPointerPos;
    private boolean were2PointersDown = false;
    private float mPrevious2PointerDistance;
    private final GLESSnapshot snapshot;

    public GLESSurfaceView(Context context, GLESSnapshot snapshot) {
        super(context);
        setEGLContextClientVersion(2);
        mRenderer = new GLESRenderer(context, snapshot);
        setRenderer(mRenderer);
        this.requestFocus();
        this.setFocusableInTouchMode(true);
        this.snapshot = snapshot;
        prevMidPointerPos = new PointF();
    }

    @Override
    public void onResume() {
        super.onResume();
        PreferenceManager.getDefaultSharedPreferences(getContext()).registerOnSharedPreferenceChangeListener(preferenceChangeListener);
    }

    @Override
    public void onPause() {
        PreferenceManager.getDefaultSharedPreferences(getContext()).unregisterOnSharedPreferenceChangeListener(preferenceChangeListener);
        super.onPause();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        mRenderer.hideLegend();
        int pointerCount = e.getPointerCount();
        List<Integer> validPointers = new ArrayList<>();
        for (int i = 0; i < pointerCount; i++) {
            if (ignoreFingerTouch &&
                    e.getToolType(i) == MotionEvent.TOOL_TYPE_FINGER) {
                continue;
            }
            validPointers.add(i);
        }
        if (validPointers.size() == 0) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                if (validPointers.size() == 1) {
                    float x = e.getX(validPointers.get(0));
                    float y = e.getY(validPointers.get(0));
                    float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                    return snapshot.actionMove(worldXY[0], worldXY[1]);
                } else if (validPointers.size() == 2) {
                    float x1 = e.getX(validPointers.get(0));
                    float y1 = e.getY(validPointers.get(0));
                    float x2 = e.getX(validPointers.get(1));
                    float y2 = e.getY(validPointers.get(1));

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
                    return true;
                }
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                float x = e.getX(validPointers.get(0));
                float y = e.getY(validPointers.get(0));
                final float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                mRenderer.mouseX = worldXY[0];
                mRenderer.mouseY = worldXY[1];
                snapshot.actionDown(worldXY[0], worldXY[1], validPointers.size());

                // From: https://stackoverflow.com/questions/3756383#3756619
                //
                // If you return true from an ACTION_DOWN event you are interested in the rest of the events in that
                // gesture. A "gesture" in this case means all events until the final ACTION_UP or ACTION_CANCEL.
                // Returning false from an ACTION_DOWN means you do not want the event and other views will have the
                // opportunity to handle it. If you have overlapping views this can be a sibling view. If not it will
                // bubble up to the parent.
                return true;
            }
            case MotionEvent.ACTION_POINTER_UP:
                were2PointersDown = false;
                break;
            case MotionEvent.ACTION_UP:
                float x = e.getX(validPointers.get(0));
                float y = e.getY(validPointers.get(0));
                final float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                return snapshot.actionUp(worldXY[0], worldXY[1]);
        }
        return false;
    }

    public float getZoomFactor() {
        return mRenderer.getZoomFactor();
    }

    public void setZoomFactor(float zoomFactor) {
        mRenderer.setZoomFactor(zoomFactor);
    }

    public float getEyeX() {
        return mRenderer.getEyeX();
    }

    public void setEyeX(float eyeX) {
        mRenderer.setEyeX(eyeX);
    }

    public float getEyeY() {
        return mRenderer.getEyeY();
    }

    public void setEyeY(float eyeY) {
        mRenderer.setEyeY(eyeY);
    }

    public void showLegend(Context context, final int resourceID) {
        mRenderer.showLegend(context, resourceID);
    }
}