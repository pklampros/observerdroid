package net.orangevertex.observerdroid.model;

import java.util.List;
import java.util.Map;

/**
 * The purpose of this class is to hold data that's used across all
 * snapshots
 * Created by Petros Koutsolampros on 2019-04-22.
 */
public class Observation {
    public static Observation INSTANCE;
    Map<Integer, ActiveEntityType> activeEntityTypes;

    public static void createInstance() {
        if (null == INSTANCE) INSTANCE = new Observation();
    }

    public void setActiveEntityTypes(Map<Integer, ActiveEntityType> activeEntityTypes) {
        this.activeEntityTypes = activeEntityTypes;
    }

    public ActiveEntityType getActiveEntityTypeFromID(int typeID) {
        return activeEntityTypes.get(typeID);
    }
}
