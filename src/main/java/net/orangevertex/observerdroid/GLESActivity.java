package net.orangevertex.observerdroid;

import android.app.Activity;
import android.os.Bundle;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESActivity extends Activity {

    private GLESSurfaceView mGLView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create a GLSurfaceView instance and set it
        // as the ContentView for this Activity.
        mGLView = new GLESSurfaceView(this);
        setContentView(mGLView);
    }
}


