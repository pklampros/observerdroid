package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class describes entities that are defined prior to the observation
 */
class PredefinedEntity extends ActiveEntity {
    private Integer originalID;
    private final Space space;
    PredefinedEntity(Space space) {
        this.space = space;
        states = new int [] {0, 1};
    }
    void setState(int newState) {
        setStateTo(newState);
    }
}
