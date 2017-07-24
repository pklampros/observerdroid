package net.orangevertex.observerdroid.gl;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PointF;
import android.opengl.GLSurfaceView;
import android.preference.PreferenceManager;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import net.orangevertex.observerdroid.R;
import net.orangevertex.observerdroid.gl.model.GLESSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides an OpenGL ES view to render a scene on
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESSurfaceView extends GLSurfaceView {

    private final GLESRenderer mRenderer;
    private final SeekBar seekBar;
    SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            mRenderer.preferencesUpdated(getContext());
        }
    };
    private boolean ignoreFingerTouch = false;
    private PointF prevMidPointerPos;
    private boolean were2PointersDown = false;
    private float mPrevious2PointerDistance;
    private GLESSnapshot snapshot;

    public GLESSurfaceView(Activity activity, GLESSnapshot snapshot) {
        super(activity);
        setEGLContextClientVersion(2);
        mRenderer = new GLESRenderer(activity, snapshot);
        setRenderer(mRenderer);
        this.requestFocus();
        this.setFocusableInTouchMode(true);
        this.snapshot = snapshot;
        prevMidPointerPos = new PointF();

        LinearLayout overlay = (LinearLayout) activity.getLayoutInflater().inflate(R.layout.entity_seek_bar, null);

        seekBar = (SeekBar) overlay.findViewById(R.id.entity_seek_bar);
        seekBar.setMax(1);
        seekBar.setProgress(1);

        ViewGroup vg = (ViewGroup) (activity.getWindow().getDecorView().getRootView());
        vg.addView(overlay);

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
        System.out.println(super.onTouchEvent(e));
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
            case MotionEvent.ACTION_POINTER_DOWN:
                float x = e.getX(validPointers.get(0));
                float y = e.getY(validPointers.get(0));
                final float[] worldXY = mRenderer.getOrthographicTouch(x, y);
                mRenderer.mouseX = worldXY[0];
                mRenderer.mouseY = worldXY[1];
                return snapshot.actionDown(worldXY[0], worldXY[1], validPointers.size());
            case MotionEvent.ACTION_POINTER_UP:
                were2PointersDown = false;
                break;
            case MotionEvent.ACTION_UP:
                return snapshot.actionUp();
        }
        return false;
    }
}