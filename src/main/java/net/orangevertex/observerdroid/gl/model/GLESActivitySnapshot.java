package net.orangevertex.observerdroid.gl.model;


import android.util.SparseArray;
import net.orangevertex.observerdroid.model.ActiveEntity;
import net.orangevertex.observerdroid.model.Snapshot;
import net.orangevertex.observerdroid.model.Space;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * An activity snapshot is a snapshot that contains observations of activities (sitting, standing, walking, interacting) for a specific day/time/floor
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class GLESActivitySnapshot extends GLESSnapshot {
    private final SparseArray<List<ActiveEntity>> interactions;
    Date startDate;

    public GLESActivitySnapshot(Snapshot snapshot) {
        super(snapshot);
        interactions = new SparseArray<>();
    }

    ActiveEntity addEntity(Integer id, float x, float y, int state, ActiveEntity.Type type) {
        ActiveEntity activeEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(id, x, y, type.getID(), state, 0, -1, 0, getSnapshot().getID(),
                getSnapshot().getSpace().getID());
        super.addEntity(activeEntity);
        return activeEntity;
    }

    void setNextEntityState(ActiveEntity e) {
        setState(e, e.getNextState());
    }

    private void setState(ActiveEntity e, int newState) {
        e.setStateTo(newState);
        ActiveEntityDataSource.INSTANCE.updateEntity(e);
        if (e.getState() == 0) {
            for (int i = 0; i < interactions.size(); i++) {
                int key = interactions.keyAt(i);
                List<ActiveEntity> interaction = interactions.get(key);
                if (interaction.contains(e)) {
                    interaction.remove(e);
                    ActiveEntityDataSource.INSTANCE.updateEntityInteraction(e.getPrimaryIDAsStringArray(), -1);
                    if (interaction.size() == 1) {
                        ActiveEntityDataSource.INSTANCE.updateEntityInteraction(interaction.get(0).getPrimaryIDAsStringArray(), -1);
                        interactions.remove(key);
                    }
                }
            }
        }
    }

    void addInteraction(int id, List<ActiveEntity> interaction) {
        interactions.put(id, interaction);
    }

    void removeInteraction(int id) {
        interactions.remove(id);
    }


    SparseArray<List<ActiveEntity>> getInteractions() {
        return interactions;
    }

}
