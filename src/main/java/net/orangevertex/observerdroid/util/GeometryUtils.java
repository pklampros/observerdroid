package net.orangevertex.observerdroid.util;

/**
 * Created by Petros Koutsolampros on 13/07/2017.
 */
public class GeometryUtils {
    public static float[] generatePolygon(float radius, int sides, boolean close, boolean includeZ) {

        int dimensions = includeZ ? 3 : 2;
        float[] vertices = new float[sides * dimensions + (close ? dimensions : 0)];
        float angle = 2 * (float) Math.PI / (float) sides;
        for (int i = 0; i < sides; i++) {
            vertices[i * dimensions] = radius * (float) Math.sin(angle * i);
            vertices[i * dimensions + 1] = radius * (float) Math.cos(angle * i);
        }
        if (close) {
            vertices[sides * dimensions] = radius * (float) Math.sin(0);
            vertices[sides * dimensions + 1] = radius * (float) Math.cos(0);
        }
        return vertices;
    }
}
