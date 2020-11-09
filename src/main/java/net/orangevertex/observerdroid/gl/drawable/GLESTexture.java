package net.orangevertex.observerdroid.gl.drawable;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Used to render a set of lines that do not change
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESTexture {
    private static final int COORDINATES_PER_VERTEX = 2;
    private static final int vertexStride = COORDINATES_PER_VERTEX * 4;
    private static final String vertexShaderCode =
            "uniform mat4 uMVPMatrix;" +
                    "attribute vec4 vPosition;" +
                    "attribute vec2 aTexCoordinate;" +
                    "varying vec2 vTexCoordinate;" +
                    "void main() {" +
                    "  gl_Position = uMVPMatrix * vPosition;" +
                    "  vTexCoordinate = aTexCoordinate;" +
                    "}";
    private static final String fragmentShaderCode =
            "precision mediump float;" +
                    "uniform sampler2D uTexture;" +
                    "varying vec2 vTexCoordinate;" +
                    "void main() {" +
                    "  gl_FragColor = texture2D(uTexture, vTexCoordinate);" +
//                    "  gl_FragColor = vec4(1, 0, 0, 1);" +
                    "}";
    private final int vertexCount;
    private final int mProgram;
    private final int[] buffer = new int[2];
    private final int mPositionHandle;
    private final int mMVPMatrixHandle;
    private final int mTextureCoordinateDataSize = 2;
    private int mTextureUniformHandle;
    private int mTextureCoordinateHandle;
    private int mTextureDataHandle;

    public GLESTexture(final Context context, float x, float y, float width, float height, final int resourceId) {

//        final float[] textureCoordinateData = {
//                0.0f, 0.0f,
//                1.0f, 1.0f,
//                1.0f, 0.0f,
//                1.0f, 1.0f,
//                0.0f, 0.0f,
//                0.0f, 1.0f
//        };

        final float[] textureCoordinateData = {
                0.0f, 0.0f,
                1.0f, 0.0f,
                1.0f, 1.0f,
                1.0f, 1.0f,
                0.0f, 1.0f,
                0.0f, 0.0f
        };

//        final float[] coordinates = {
//                x, y,
//                x + width, y + height,
//                x + width, y,
//                x + width, y + height,
//                x, y,
//                x, y + height
//        };
        final float[] coordinates = {
                x, y,
                x + width, y,
                x + width, y + height,
                x + width, y + height,
                x, y + height,
                x, y
        };

        vertexCount = coordinates.length / COORDINATES_PER_VERTEX;

        ByteBuffer bb = ByteBuffer.allocateDirect(
                coordinates.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(coordinates);
        vertexBuffer.position(0);

        bb = ByteBuffer.allocateDirect(
                textureCoordinateData.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer textureCoordBuffer = bb.asFloatBuffer();
        textureCoordBuffer.put(textureCoordinateData);
        textureCoordBuffer.position(0);

        GLES20.glGenBuffers(2, buffer, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertexBuffer.capacity() * 4,
                vertexBuffer, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[1]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, textureCoordBuffer.capacity() * 4,
                textureCoordBuffer, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);

        int vertexShader = GLESDrawable.loadShader(GLES20.GL_VERTEX_SHADER,
                vertexShaderCode);
        int fragmentShader = GLESDrawable.loadShader(GLES20.GL_FRAGMENT_SHADER,
                fragmentShaderCode);
        mProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(mProgram, vertexShader);
        GLES20.glAttachShader(mProgram, fragmentShader);
        GLES20.glLinkProgram(mProgram);
        mMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
        mPositionHandle = GLES20.glGetAttribLocation(mProgram, "vPosition");
        mTextureUniformHandle = GLES20.glGetUniformLocation(mProgram, "uTexture");
        mTextureCoordinateHandle = GLES20.glGetAttribLocation(mProgram, "aTexCoordinate");

        mTextureDataHandle = loadTexture(context, resourceId);
    }

    public static int loadTexture(final Context context, final int resourceId) {
        final int[] textureHandle = new int[1];

        GLES20.glGenTextures(1, textureHandle, 0);

        if (textureHandle[0] != 0) {
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;   // No pre-scaling

            // Read in the resource
            final Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), resourceId, options);

            // Bind to the texture in OpenGL
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureHandle[0]);

            // Set filtering
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);

            // Load the bitmap into the bound texture.
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);

            // Recycle the bitmap, since its data has been loaded into OpenGL.
            bitmap.recycle();
        }

        if (textureHandle[0] == 0) {
            throw new RuntimeException("Error loading texture.");
        }

        return textureHandle[0];
    }

    public void draw(float[] mvpMatrix) {
        GLES20.glUseProgram(mProgram);
        GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mvpMatrix, 0);

        GLES20.glEnableVertexAttribArray(mPositionHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[0]);
        GLES20.glVertexAttribPointer(mPositionHandle, COORDINATES_PER_VERTEX,
                GLES20.GL_FLOAT, false,
                vertexStride, 0);

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTextureDataHandle);
        GLES20.glUniform1i(mTextureUniformHandle, 0);

        GLES20.glEnableVertexAttribArray(mTextureCoordinateHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer[1]);
        GLES20.glVertexAttribPointer(mTextureCoordinateHandle, COORDINATES_PER_VERTEX,
                GLES20.GL_FLOAT, false,
                vertexStride, 0);

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount);

        GLES20.glDisableVertexAttribArray(mPositionHandle);
        GLES20.glDisableVertexAttribArray(mTextureCoordinateHandle);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }
}