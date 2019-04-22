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

    public static float[] generateTorusStrip(float radius1, float radius2, int sides, boolean close, boolean includeZ) {

        int dimensions = includeZ ? 3 : 2;
        float[] vertices = new float[sides * 2 * dimensions + 2 * dimensions + (close ? dimensions : 0)];
        float angle = 2 * (float) Math.PI / (float) sides;
        for (int i = 0; i < sides; i++) {
            vertices[i * 2 * dimensions] = radius1 * (float) Math.sin(angle * i);
            vertices[i * 2 * dimensions + 1] = radius1 * (float) Math.cos(angle * i);
            vertices[i * 2 * dimensions + dimensions] = radius2 * (float) Math.sin(angle * i);
            vertices[i * 2 * dimensions + dimensions + 1] = radius2 * (float) Math.cos(angle * i);
        }
        vertices[sides * 2 * dimensions] = radius1 * (float) Math.sin(0);
        vertices[sides * 2 * dimensions + 1] = radius1 * (float) Math.cos(0);
        vertices[sides * 2 * dimensions + dimensions] = radius2 * (float) Math.sin(0);
        vertices[sides * 2 * dimensions + dimensions + 1] = radius2 * (float) Math.cos(0);
        if (close) {
            vertices[sides * 2 * dimensions] = radius1 * (float) Math.sin(0);
            vertices[sides * 2 * dimensions + 1] = radius1 * (float) Math.cos(0);
        }
        return vertices;
    }

    /**
     * Returns a radius with the 3rd dimension as 0 if the inner circle or 1 if the outer
     *
     * @return
     */
    public static float[] generateAdaptiveTorusStrip(float innerRadius, float outerRadius, int sides, boolean close) {
        float[] vertices = generateTorusStrip(innerRadius, outerRadius, sides, close, true);
        for (int i = 5; i < vertices.length; i += 6) {
            vertices[i] = 1;
        }
        return vertices;
    }
}
