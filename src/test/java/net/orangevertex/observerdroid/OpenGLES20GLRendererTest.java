package net.orangevertex.observerdroid;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Created by Petros Koutsolampros on 20/02/2017.
 */
public class OpenGLES20GLRendererTest {

    @Test
    public void getOrthographicTouch() throws Exception {
        int width = 1200;
        int height = 1662;
        OpenGLES20GLRenderer renderer = new OpenGLES20GLRenderer();
        renderer.setWindowData(width, height);
        int x, y;
        float[] xy;

        x = 600;
        y = 831;
        // starting zoom factor = 1
        xy = renderer.getOrthographicTouch(x, y);
        assertEquals(0, xy[0], 0.001);
        assertEquals(0, xy[1], 0.001);

//        renderer.zoomBy(2f); // will increase zoom factor to 2
//        xy = renderer.getOrthographicTouch(x, y);
//        assertEquals(0, xy[0], 0.001);
//        assertEquals(0, xy[1], 0.001);
//
//        x = 394;
//        y = 744;
//        xy = renderer.getOrthographicTouch(x, y);
//        assertEquals(-0.49578816f, xy[0], 0.001);
//        assertEquals(0.20938635f, xy[1], 0.001);
    }

}