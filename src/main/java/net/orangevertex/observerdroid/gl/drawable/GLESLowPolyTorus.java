package net.orangevertex.observerdroid.gl.drawable;

import android.opengl.GLES20;
import net.orangevertex.observerdroid.util.GeometryUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * A low-poly torus
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESLowPolyTorus {
    private static final int COORDS_PER_VERTEX = 3;
    private static final float[] coordinates = GeometryUtils.generateAdaptiveTorusStrip(
            1, 1f, 12, false);
    private static final int vertexStride = COORDS_PER_VERTEX * 4;
    private static final String vertexShaderCode =
            "uniform mat4 uMVPMatrix;" +
                    "attribute vec4 vPosition;" +
                    "uniform vec2 fRadius;" +
                    "uniform vec2 wOffset;" +
                    "void main() {" +
                    "  float radius = fRadius[0] + (vPosition[2] * fRadius[1]);" +
                    "  vec4 fPosition = vec4(vPosition[0] * radius + wOffset[0]" +
                    "  , vPosition[1] * radius + wOffset[1],0,1);" +
                    "  gl_Position = uMVPMatrix * fPosition;" +
                    "}";
    private static final String fragmentShaderCode =
            "precision mediump float;" +
                    "uniform vec4 vColor;" +
                    "void main() {" +
                    "  gl_FragColor = vColor;" +
                    "}";
    private final int vertexCount = coordinates.length / COORDS_PER_VERTEX;
    private final int mProgram;
    private final float[] color = new float[]{0, 1, 0, 1};
    private final FloatBuffer vertexBuffer;
    private final int mPositionHandle;
    private final int mOffsetHandle;
    private final int mRadiusHandle;
    private final int mColorHandle;
    private final int mMVPMatrixHandle;
    private final int[] buffer = new int[1];

    public GLESLowPolyTorus(float innerRadius, float outerRadius) {
        ByteBuffer bb = ByteBuffer.allocateDirect(
                coordinates.length * 4);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(coordinates);
        vertexBuffer.position(0);
        GLES20.glGenBuffers(1, buffer, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertexBuffer.capacity() * 4,
                vertexBuffer, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        int vertexShader = GLESDrawable.loadShader(GLES20.GL_VERTEX_SHADER,
                vertexShaderCode);
        int fragmentShader = GLESDrawable.loadShader(GLES20.GL_FRAGMENT_SHADER,
                fragmentShaderCode);
        mProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(mProgram, vertexShader);
        GLES20.glAttachShader(mProgram, fragmentShader);
        GLES20.glLinkProgram(mProgram);
        mPositionHandle = GLES20.glGetAttribLocation(mProgram, "vPosition");
        mOffsetHandle = GLES20.glGetUniformLocation(mProgram, "wOffset");
        mRadiusHandle = GLES20.glGetUniformLocation(mProgram, "fRadius");
        mMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
        mColorHandle = GLES20.glGetUniformLocation(mProgram, "vColor");
        GLES20.glUseProgram(mProgram);
        GLES20.glUniform2fv(mRadiusHandle, 1, new float [] {innerRadius, outerRadius}, 0);
    }

    public void draw(float[] mvpMatrix, float[] offset) {
        draw(mvpMatrix, offset, color);
    }

    public void draw(float[] mvpMatrix, float[] offset, float[] color) {
        GLES20.glUseProgram(mProgram);
        GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mvpMatrix, 0);
        GLES20.glEnableVertexAttribArray(mPositionHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glVertexAttribPointer(mPositionHandle, COORDS_PER_VERTEX,
                GLES20.GL_FLOAT, false,
                vertexStride, 0);
        GLES20.glUniform4fv(mColorHandle, 1, color, 0);
        GLES20.glUniform2fv(mOffsetHandle, 1, offset, 0);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, vertexCount);
        GLES20.glDisableVertexAttribArray(mPositionHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }
}