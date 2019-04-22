package net.orangevertex.observerdroid.gl.model;

import android.graphics.PointF;
import net.orangevertex.observerdroid.gl.drawable.GLESLowPolyDisk;
import net.orangevertex.observerdroid.gl.drawable.GLESLowPolyTorus;
import net.orangevertex.observerdroid.model.ActiveEntity;

/**
 * Holds information to render a HUD over an entity. Meant as a singleton
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class GLESActiveEntityHUD {
    private boolean show = false;
    private PointF location = new PointF(0,0);
    private GLESLowPolyDisk lowPolyTorus;
    private static final float [] colour = new float [] {0, 0, 0, 0.2f};

    public void setShow(boolean show) {
        this.show = show;
    }

    public void setLocation(float x, float y) {
        this.location.x = x;
        this.location.y = y;
    }

    public void initGL() {
        lowPolyTorus = new GLESLowPolyDisk(ActiveEntity.activeEntityRadius*5f);
    }

    public void draw(float[] mMVPMatrix) {
        if(show) {
            lowPolyTorus.draw(mMVPMatrix, new float[]{location.x, location.y}, colour);
        }
    }
}
