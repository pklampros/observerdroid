package net.orangevertex.observerdroid.gl.model;

import android.graphics.PointF;
import android.opengl.GLES20;

import net.orangevertex.observerdroid.gl.drawable.GLESDisk;
import net.orangevertex.observerdroid.gl.drawable.GLESMultiLine;
import net.orangevertex.observerdroid.model.ActiveEntity;

/**
 * Holds information to render a HUD over an entity. Meant as a singleton
 * Created by Petros Koutsolampros on 2019-04-13.
 */
class GLESActiveEntityHUD {
    private boolean show = false;
    private final PointF location = new PointF(0, 0);
    private GLESDisk lowPolyTorus;
    private GLESMultiLine item1, item2;
    private GLESDisk item1dsk, item2dsk;
    private static final float[] hudColour = new float[]{0, 0, 0, 0.2f};
    private static final float[] item1ColourOff = new float[]{0, 0, 0, 0.4f};
    private static final float[] item1ColourOn = new float[]{1, 0, 0, 0.7f};
    boolean init = false;

    public void setShow(boolean show) {
        this.show = show;
    }

    public void setLocation(float x, float y) {
        this.location.x = x;
        this.location.y = y;
        init = false;
    }

    private float [] getItem1Coords(float posX, float posY) {
        float[] coords = new float[]{0653.5709f, -0112.5763f,
                0458.1334f, -0076.0763f,
                0345.0954f, 0097.6515f,
                0327.9832f, 0265.9212f,
                0387.8758f, 0457.0071f,
                0490.5489f, 0676.6133f,
                0633.1503f, 0856.2910f,
                0835.6443f, 1038.8210f,
                1018.1741f, 1170.0142f,
                1226.3723f, 1249.8710f,
                1323.3413f, 1281.2433f,
                1388.9379f, 1284.0954f,
                1485.9069f, 1272.6872f,
                1582.8759f, 1232.7588f,
                1676.9928f, 1167.1622f,
                1719.7732f, 1081.6013f,
                1724.5084f, 0958.3611f,
                1417.4582f, 0776.4342f,
                1346.1575f, 0790.6945f,
                1240.6324f, 0924.7398f,
                1149.3675f, 0953.2601f,
                961.13363f, 0830.6229f,
                767.19569f, 0630.9808f,
                661.67063f, 0459.8591f,
                673.07875f, 0382.8544f,
                812.82815f, 0263.0692f,
                835.64437f, 0191.7684f,
                0653.5709f, -0112.5763f};
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        for (int i = 0; i < coords.length; i += 2) {
            if (coords[i] < minX) minX = coords[i];
            if (coords[i] > maxX) maxX = coords[i];
            if (coords[i + 1] < minY) minY = coords[i + 1];
            if (coords[i + 1] > maxY) maxY = coords[i + 1];
        }
        float centX = (minX + maxX) * 0.5f;
        float centY = (minY + maxY) * 0.5f;
        float rangeX = maxX - minX;

        for (int i = 0; i < coords.length; i += 2) {
            coords[i] = ActiveEntity.activeEntityRadius * 1.5f * (coords[i] - centX) / rangeX + posX;
            coords[i + 1] = ActiveEntity.activeEntityRadius * 1.5f * (coords[i + 1] - centY) / rangeX + posY;
        }
        return coords;
    }

    private float [] getItem2Coords(float posX, float posY) {
        float[] coords = new float[]{
                0.1485180989146357f, -0.4869426253747378f, 0.1485180989146357f, -0.2952336152060582f,
                0.1485180989146357f, -0.2952336152060582f, 0.3437078343236877f, -0.1000438797970061f,
                0.3437078343236877f, -0.1000438797970061f, 0.6598021994875581f, -0.1000438797970061f,
                0.6598021994875581f, -0.1000438797970061f, 0.6861892330087081f, -0.1264309133181562f,
                0.6861892330087081f, -0.1264309133181562f, 0.6861892330087081f, -0.5392636549282486f,
                0.6861892330087081f, -0.5392636549282486f, 0.6620617521933259f, -0.5633911357436308f,
                0.6620617521933259f, -0.5633911357436308f, 0.5552316979101022f, -0.5633911357436308f,
                0.1485180989146357f, -0.2952336152060582f, 0.309709309050973f, -0.2952336152060582f,
                0.309709309050973f, -0.2952336152060582f, 0.3437078343236877f, -0.2612350899333435f,
                0.3437078343236877f, -0.1000438797970061f, 0.3437078343236877f, -0.2612350899333435f,
                0.6861892330087082f, -0.2343207240190336f, 0.868149422026434f, -0.3041103850945177f,
                0.868149422026434f, -0.3041103850945177f, 0.8844106811922358f, -0.3466342374310045f,
                0.8844106811922358f, -0.3466342374310045f, 0.7432375932552873f, -0.7179716303592869f,
                0.7432375932552873f, -0.7179716303592869f, 0.7019015976682823f, -0.7369134768749604f,
                0.7019015976682823f, -0.7369134768749604f, 0.511296851246982f, -0.6645901314318508f,
                0.1010352457361112f, -0.7866727303107944f, 0.1206957231232408f, -0.8202827160758729f,
                0.1206957231232408f, -0.8202827160758729f, 0.175223528495863f, -0.8603871196184655f,
                0.175223528495863f, -0.8603871196184655f, 0.2340322832444031f, -0.8822918182456049f,
                0.2340322832444031f, -0.8822918182456049f, 0.2645898285300774f, -0.8822918182456049f,
                0.2645898285300774f, -0.8822918182456049f, 0.2939941651980717f, -0.8673043928691441f,
                0.2939941651980717f, -0.8673043928691441f, 0.2939941651980717f, -0.8332943975274531f,
                0.2939941651980717f, -0.8332943975274531f, 0.2715085103482835f, -0.7917906209716961f,
                0.2715085103482835f, -0.7917906209716961f, 0.2329351678662448f, -0.7589122614920996f,
                0.2329351678662448f, -0.7589122614920996f, 0.1877886583823169f, -0.7332742061129949f,
                0.1877886583823169f, -0.7332742061129949f, 0.1430032949222522f, -0.7231634227448041f,
                0.1430032949222522f, -0.7231634227448041f, 0.1057768052230301f, -0.7275214196417466f,
                0.1057768052230301f, -0.7275214196417466f, 0.0916717120107791f, -0.7501224709317564f,
                0.0916717120107791f, -0.7501224709317564f, 0.1010352457361112f, -0.7866727303107944f,
                0.1598161073018582f, -0.7269590981763949f, 0.1819832116250239f, -0.6661455311410265f,
                0.1819832116250239f, -0.6661455311410265f, 0.1914263334585229f, -0.6041873370157163f,
                0.1914263334585229f, -0.6041873370157163f, 0.1914263334585229f, -0.5711272469858955f,
                0.1914263334585229f, -0.5711272469858955f, 0.1976920052998707f, -0.5526451403877815f,
                0.1976920052998707f, -0.5526451403877815f, 0.2243115446522523f, -0.5441434124681593f,
                0.2243115446522523f, -0.5441434124681593f, 0.2720049640122824f, -0.5556023048538208f,
                0.2720049640122824f, -0.5556023048538208f, 0.3396630175334678f, -0.5914575642438252f,
                0.3396630175334678f, -0.5914575642438252f, 0.4000995471725731f, -0.6518940938829303f,
                0.4000995471725731f, -0.6518940938829303f, 0.4215682654133559f, -0.6948841070612275f,
                0.4215682654133559f, -0.6948841070612275f, 0.4176686861985673f, -0.7247207411777481f,
                0.4176686861985673f, -0.7247207411777481f, 0.3750169011531312f, -0.7418562463270462f,
                0.3750169011531312f, -0.7418562463270462f, 0.3221813029926182f, -0.7690127659830069f,
                0.3221813029926182f, -0.7690127659830069f, 0.2813106905896733f, -0.8098833783859516f,
                0.3396630175334678f, -0.5914575642438252f, 0.4131341705906096f, -0.4852643588192081f
        };
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        for (int i = 0; i < coords.length; i += 2) {
            if (coords[i] < minX) minX = coords[i];
            if (coords[i] > maxX) maxX = coords[i];
            if (coords[i + 1] < minY) minY = coords[i + 1];
            if (coords[i + 1] > maxY) maxY = coords[i + 1];
        }
        float centX = (minX + maxX) * 0.5f;
        float centY = (minY + maxY) * 0.5f;
        float rangeX = maxX - minX;

        for (int i = 0; i < coords.length; i += 2) {
            coords[i] = ActiveEntity.activeEntityRadius * 1.5f * (coords[i] - centX) / rangeX + posX;
            coords[i + 1] = ActiveEntity.activeEntityRadius * 1.5f * (coords[i + 1] - centY) / rangeX + posY;
        }
        return coords;
    }

    public void initGL() {
        lowPolyTorus = new GLESDisk(ActiveEntity.activeEntityRadius * 5f, 24);
        item1dsk = new GLESDisk(ActiveEntity.activeEntityRadius * 1.5f, 16);
        item1 = new GLESMultiLine(getItem1Coords(location.x - ActiveEntity.activeEntityRadius * 3f, location.y), GLES20.GL_LINE_STRIP);
        item2dsk = new GLESDisk(ActiveEntity.activeEntityRadius * 1.5f, 16);
        item2 = new GLESMultiLine(getItem2Coords(location.x, location.y - ActiveEntity.activeEntityRadius * 3f), GLES20.GL_LINES);
        init = true;
    }

    public void draw(float[] mMVPMatrix, ActiveEntity hudEntity) {
        if (show) {
            lowPolyTorus.draw(mMVPMatrix, new float[]{location.x, location.y}, hudColour);
            if (null != hudEntity) {
                if (!init) {
                    initGL();
                }
                if (hudEntity.getFlagBit() == 1) {
                    item1dsk.draw(mMVPMatrix, new float[]{location.x - ActiveEntity.activeEntityRadius * 3f, location.y}, item1ColourOn);
                } else {
                    item1dsk.draw(mMVPMatrix, new float[]{location.x - ActiveEntity.activeEntityRadius * 3f, location.y}, item1ColourOff);
                }
                item1.draw(mMVPMatrix);
                if (null == hudEntity.getComment() || hudEntity.getComment().equals("")) {
                    item2dsk.draw(mMVPMatrix, new float[]{location.x, location.y - ActiveEntity.activeEntityRadius * 3f}, item1ColourOff);
                } else {
                    item2dsk.draw(mMVPMatrix, new float[]{location.x, location.y - ActiveEntity.activeEntityRadius * 3f}, item1ColourOn);
                }
                item2.draw(mMVPMatrix);
            }
        }
    }

    public boolean getShow() {
        return show;
    }
}
