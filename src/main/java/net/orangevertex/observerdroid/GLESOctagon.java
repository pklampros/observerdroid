package net.orangevertex.observerdroid;

import android.opengl.GLES20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 */
class GLESOctagon {

    // number of coordinates per vertex in this array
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
    private static final int vertexStride = COORDS_PER_VERTEX * 4; // 4 bytes per vertex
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

    public GLESOctagon() {
        // initialize vertex byte buffer for shape coordinates
        ByteBuffer bb = ByteBuffer.allocateDirect(
                // (# of coordinate values * 4 bytes per float)
                squareCoordinates.length * 4);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(squareCoordinates);
        vertexBuffer.position(0);

        int vertexShader = GLESRenderer.loadShader(GLES20.GL_VERTEX_SHADER,
                vertexShaderCode);
        int fragmentShader = GLESRenderer.loadShader(GLES20.GL_FRAGMENT_SHADER,
                fragmentShaderCode);

        // create empty OpenGL ES Program
        mProgram = GLES20.glCreateProgram();

        // add the vertex shader to program
        GLES20.glAttachShader(mProgram, vertexShader);

        // add the fragment shader to program
        GLES20.glAttachShader(mProgram, fragmentShader);

        // creates OpenGL ES program executables
        GLES20.glLinkProgram(mProgram);
        // get handle to vertex shader's vPosition member
        mPositionHandle = GLES20.glGetAttribLocation(mProgram, "vPosition");
        System.out.println("mPositionHandle " + mPositionHandle);
        mOffsetHandle = GLES20.glGetUniformLocation(mProgram, "wOffset");
        System.out.println("mOffsetHandle " + mOffsetHandle);
        // get handle to shape's transformation matrix
        mMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
        System.out.println("mMVPMatrixHandle " + mMVPMatrixHandle);
        // get handle to fragment shader's vColor member
        mColorHandle = GLES20.glGetUniformLocation(mProgram, "vColor");
        System.out.println("mColorHandle " + mColorHandle);
    }

    public void draw(float[] mvpMatrix, float[] offset) {
        // Add program to OpenGL ES environment
        GLES20.glUseProgram(mProgram);

        // Pass the projection and view transformation to the shader
        GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mvpMatrix, 0);

        // Enable a handle to the triangle vertices
        GLES20.glEnableVertexAttribArray(mPositionHandle);

        // Prepare the triangle coordinate data
        GLES20.glVertexAttribPointer(mPositionHandle, COORDS_PER_VERTEX,
                GLES20.GL_FLOAT, false,
                vertexStride, vertexBuffer);

        // Set color for drawing the triangle
        GLES20.glUniform4fv(mColorHandle, 1, color, 0);

        GLES20.glUniform2fv(mOffsetHandle, 1, offset, 0);

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, vertexCount);
//        GLES20.glDrawElements(
//                GLES20.GL_TRIANGLE_STRIP, drawOrder.length,
//                GLES20.GL_UNSIGNED_SHORT, drawListBuffer);

        // Disable vertex array
        GLES20.glDisableVertexAttribArray(mPositionHandle);
    }
}