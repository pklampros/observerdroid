package net.orangevertex.observerdroid.model;


import android.graphics.RectF;
import net.orangevertex.observerdroid.model.datasource.SpaceDataSource;

import java.util.List;

/**
 * Contains information about spaces (floors or parts of floors) to be observed
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class Space {
    private final int ID;
    private final String alias;
    private final String floor;
    private String site;
    private String building;

    public Space(int ID, String alias) {
        this.ID = ID;
        this.alias = alias;
        String[] elms = alias.split("_");
        floor = elms[elms.length - 1];
        if (elms.length > 1)
            building = elms[elms.length - 2];
        if (elms.length > 2)
            site = elms[elms.length - 3];
        if (elms.length > 3)
            for (int i = elms.length - 4; i > -1; i--)
                site += elms[i] + "_" + site;
    }

    public List<PersistentEntity> getPersistentEntitiesFromDB() {
        return SpaceDataSource.INSTANCE.getSpacePersistentEntities(ID);
    }

    public float[] getLineCoordsFromDB() {
        return SpaceDataSource.INSTANCE.getSpaceLines(ID);
    }

    public RectF getBoundingBoxFromDB() {
        return SpaceDataSource.INSTANCE.getSpaceBoundingBox(ID);
    }

    public int getID() {
        return ID;
    }

    public String getAlias() {
        return alias;
    }
}