package net.orangevertex.observerdroid;

import android.opengl.GLES20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * An octagon OpenGL geometry
 * Created by Petros Koutsolampros on 16/02/2017.
 */
class GLESOctagon {
    private static final int COORDS_PER_VERTEX = 2;
    private static final float[] squareCoordinates = {
            0.0f * 500f, 0.0f * 500f,
            0.5f * 500f, 0.2071f * 500f,
            0.2071f * 500f, 0.5f * 500f,
            -0.2071f * 500f, 0.5f * 500f,
            -0.5f * 500f, 0.2071f * 500f,
            -0.5f * 500f, -0.2071f * 500f,
            -0.2071f * 500f, -0.5f * 500f,
            0.2071f * 500f, -0.5f * 500f,
            0.5f * 500f, -0.2071f * 500f,
            0.5f * 500f, 0.2071f * 500f};
    private static final int vertexStride = COORDS_PER_VERTEX * 4;
    private static final String vertexShaderCode =
            "uniform mat4 uMVPMatrix;" +
                    "attribute vec4 vPosition;" +
                    "uniform vec2 wOffset;" +
                    "void main() {" +
                    "  vec4 fPosition = vec4(vPosition[0] + wOffset[0]" +
                    "  , vPosition[1] + wOffset[1],0,1);" +
                    "  gl_Position = uMVPMatrix * fPosition;" +
                    "}";
    private static final String fragmentShaderCode =
            "precision mediump float;" +
                    "uniform vec4 vColor;" +
                    "void main() {" +
                    "  gl_FragColor = vColor;" +
                    "}";
    private final int vertexCount = squareCoordinates.length / COORDS_PER_VERTEX;
    private final int mProgram;
    private final float[] color = new float[]{0, 1, 0, 1};
    private final FloatBuffer vertexBuffer;
    private final int mPositionHandle;
    private final int mOffsetHandle;
    private final int mColorHandle;
    private final int mMVPMatrixHandle;
    private final int buffer[] = new int[1];

    GLESOctagon() {
        ByteBuffer bb = ByteBuffer.allocateDirect(
                squareCoordinates.length * 4);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(squareCoordinates);
        vertexBuffer.position(0);
        GLES20.glGenBuffers(1, buffer, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertexBuffer.capacity() * 4,
                vertexBuffer, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        int vertexShader = GLESRenderer.loadShader(GLES20.GL_VERTEX_SHADER,
                vertexShaderCode);
        int fragmentShader = GLESRenderer.loadShader(GLES20.GL_FRAGMENT_SHADER,
                fragmentShaderCode);
        mProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(mProgram, vertexShader);
        GLES20.glAttachShader(mProgram, fragmentShader);
        GLES20.glLinkProgram(mProgram);
        mPositionHandle = GLES20.glGetAttribLocation(mProgram, "vPosition");
        mOffsetHandle = GLES20.glGetUniformLocation(mProgram, "wOffset");
        mMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
        mColorHandle = GLES20.glGetUniformLocation(mProgram, "vColor");
    }

    void draw(float[] mvpMatrix, float[] offset) {
        draw(mvpMatrix, offset, color);
    }

    void draw(float[] mvpMatrix, float[] offset, float[] color) {
        GLES20.glUseProgram(mProgram);
        GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mvpMatrix, 0);
        GLES20.glEnableVertexAttribArray(mPositionHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glVertexAttribPointer(mPositionHandle, COORDS_PER_VERTEX,
                GLES20.GL_FLOAT, false,
                vertexStride, 0);
        GLES20.glUniform4fv(mColorHandle, 1, color, 0);
        GLES20.glUniform2fv(mOffsetHandle, 1, offset, 0);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, vertexCount);
        GLES20.glDisableVertexAttribArray(mPositionHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }
}