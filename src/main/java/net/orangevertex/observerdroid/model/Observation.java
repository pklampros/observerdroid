package net.orangevertex.observerdroid.model;

import java.util.Map;

/**
 * The purpose of this class is to hold data that's used across all
 * snapshots
 * Created by Petros Koutsolampros on 2019-04-22.
 */
public class Observation {
    public static Observation INSTANCE;
    Map<Integer, ActiveEntityType> activeEntityTypes;
    int defaultEntityType;

    public static void createInstance() {
        if (null == INSTANCE) INSTANCE = new Observation();
    }

    public void setActiveEntityTypes(Map<Integer, ActiveEntityType> activeEntityTypes, Integer defaultEntityType) {
        this.activeEntityTypes = activeEntityTypes;
        if (null == defaultEntityType) {
            this.defaultEntityType = activeEntityTypes.values().iterator().next().getID();
        } else {
            this.defaultEntityType = defaultEntityType;
        }
    }

    public ActiveEntityType getActiveEntityTypeFromID(int typeID) {
        return activeEntityTypes.get(typeID);
    }

    public int getDefaultActiveEntityType() {
        return defaultEntityType;
    }
}
