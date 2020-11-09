package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityTypeState {
    final int ID;
    private final String name;
    final float[] colour;
    final boolean isCollectable;
    public final boolean inRotation;
    public final int order;

    public ActiveEntityTypeState(int ID, String name, float[] colour, boolean canInteract,
                                 boolean inRotation, int order) {
        this.ID = ID;
        this.name = name;
        this.colour = colour;
        this.isCollectable = canInteract;
        this.inRotation = inRotation;
        this.order = order;
    }

    public int getID() {
        return ID;
    }
}
