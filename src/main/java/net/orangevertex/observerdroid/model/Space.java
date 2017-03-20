package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 */

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Space {
    final int idInDB = -1;
    private final String alias;
    private final String floor;
    //    List<DXFEntity> dxfEntities;
    private final List<PredefinedEntity> predefinedEntities;
    float offsetX, offsetY;
    private String site;
    private String building;

    public Space(String alias) {
        this.alias = alias;
        predefinedEntities = new CopyOnWriteArrayList<>();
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
}