package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityTypeState {
    final int ID;
    private final String name;
    final float[] colour;
    final boolean isCollectable;
    private final boolean inRotation;

    public ActiveEntityTypeState(int ID, String name, float[] colour, boolean canInteract, boolean inRotation) {
        this.ID = ID;
        this.name = name;
        this.colour = colour;
        this.isCollectable = canInteract;
        this.inRotation = inRotation;
    }

    public int getID() {
        return ID;
    }
}
