package net.orangevertex.observerdroid;

import net.orangevertex.observerdroid.util.GeometryUtils;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class GeometryUtilsTest {
    private static float DELTA = 0.0001f;

    @Test
    public void generatePolygonTest() throws Exception {

        float[] coordinatesExpected = new float[]{
                0.0f, 250.0f,
                176.77669f, 176.77669f,
                250.0f, 0.0f,
                176.77669f, -176.77669f,
                0.0f, -250.0f,
                -176.77672f, -176.77666f,
                -250.0f, 0.0f,
                -176.77663f, 176.77675f};
        float[] coordinatesActual = GeometryUtils.generatePolygon(250, 8, false, false);

        assertArrayEquals(coordinatesExpected, coordinatesActual, DELTA);
    }

    @Test
    public void generatePolygonTestClosed() throws Exception {

        float[] coordinatesExpected = new float[]{
                0.0f, 250.0f,
                176.77669f, 176.77669f,
                250.0f, 0.0f,
                176.77669f, -176.77669f,
                0.0f, -250.0f,
                -176.77672f, -176.77666f,
                -250.0f, 0.0f,
                -176.77663f, 176.77675f,
                0.0f, 250.0f};
        float[] coordinatesActual = GeometryUtils.generatePolygon(250, 8, true, false);

        assertArrayEquals(coordinatesExpected, coordinatesActual, DELTA);
    }

    @Test
    public void generatePolygonTestIncludeZ() throws Exception {

        float[] coordinatesExpected = new float[]{
                0.0f, 250.0f, 0.0f,
                176.77669f, 176.77669f, 0.0f,
                250.0f, 0.0f, 0.0f,
                176.77669f, -176.77669f, 0.0f,
                0.0f, -250.0f, 0.0f,
                -176.77672f, -176.77666f, 0.0f,
                -250.0f, 0.0f, 0.0f,
                -176.77663f, 176.77675f, 0.0f};
        float[] coordinatesActual = GeometryUtils.generatePolygon(250, 8, false, true);

        assertArrayEquals(coordinatesExpected, coordinatesActual, DELTA);
    }
}