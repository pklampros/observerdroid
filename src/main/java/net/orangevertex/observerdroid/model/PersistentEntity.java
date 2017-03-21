package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class describes entities that are persistent across the observation
 */
public class PersistentEntity extends ActiveEntity {

    public PersistentEntity(float posX, float posY) {
        setX(posX);
        setY(posY);
        states = new int[]{0, 1};
    }

}
