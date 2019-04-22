package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityTypeState {
    int ID;
    String name;
    float[] colour;
    boolean canInteract;

    public ActiveEntityTypeState(int ID, String name, float[] colour, boolean canInteract) {
        this.ID = ID;
        this.name = name;
        this.colour = colour;
        this.canInteract = canInteract;
    }

    public int getID() {
        return ID;
    }
}
