package net.orangevertex.observerdroid.model;

import java.util.List;
import java.util.ArrayList;

/**
 * An active entity that can be moved and will leave a trace
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class MovableEntity extends ActiveEntity {
    private List<float[]> path;
    private Thread fadeEntityThread;
    private int startLife;
    private int life;
    private boolean hasChanged = false;

    MovableEntity(float x, float y, float[] colour) {
        this.x = x;
        this.y = y;
        this.colour = colour;
        path = new ArrayList<>();
        path.add(new float[]{x, y});
    }

    public void addToPath(float x, float y) {
        path.add(new float[]{x, y});
        hasChanged = true;
    }

    private void setLife(int life) {
        this.startLife = life;
        this.life = life;
        setFade();
    }

    private boolean isAlive() {
        return life > 0;
    }

    private void reduceLife() {
        // allow the colour to fade away
        life--;
        setFade();
    }

//    private void setFade() { // 0 to 1;
//        int a = (int) (255 * life / (float) startLife);
//        int r = (col >> 16) & 0xFF;
//        int g = (col >> 8) & 0xFF;
//        int b = col & 0xFF;
//        a = a << 24;
//        r = r << 16;
//        g = g << 8;
//        col = a | r | g | b;
//    }

    private void setFade() {
        colour[3] = 255 * life / (float) startLife;
    }

    void startMoving() {
        if (null != fadeEntityThread) fadeEntityThread.interrupt();
        life = startLife;
        setFade();
    }

    void startFade(final int fadeSitTime, final int fadeSitLife) {
        final MovableEntity movableEntity = this;
        setLife(fadeSitLife);
        fadeEntityThread = new Thread() {
            public void run() {
                try {
                    while (movableEntity.isAlive()) {
                        movableEntity.reduceLife();
                        sleep(fadeSitTime);
                    }
                } catch (InterruptedException e) {
                    // return;
                }
            }
        };
        fadeEntityThread.start();
    }

    public float[] getPathAsFloatArray() {
        float[] coords = new float[path.size() * 2];
        for (int i = 0; i < path.size(); i++) {
            coords[i * 2] = path.get(i)[0];
            coords[i * 2 + 1] = path.get(i)[1];
        }
        hasChanged = false;
        return coords;
    }

    public boolean hasChanged() {
        return hasChanged;
    }

    public boolean isPathValid() {
        return null != path && path.size() > 0;
    }
}
