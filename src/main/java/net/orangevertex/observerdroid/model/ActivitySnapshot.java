package net.orangevertex.observerdroid.model;


import android.util.SparseArray;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * An activity snapshot is a snapshot that contains observations of activities (sitting, standing, walking, interacting) for a specific day/time/floor
 * Created by Petros Koutsolampros on 16/02/2017.
 */
public class ActivitySnapshot extends Snapshot {
    private final List<ActiveEntity> entities;
    private final SparseArray<List<ActiveEntity>> interactions;
    Date startDate;

    public ActivitySnapshot(int idInDB, Space space, int day, int round) {
        super(idInDB, space, day, round);
        entities = new CopyOnWriteArrayList<>();
        interactions = new SparseArray<>();
    }

    ActiveEntity addEntity(Integer id, float x, float y, int state, ActiveEntity.Type type) {
        ActiveEntity activeEntity = ActiveEntityDataSource.INSTANCE.createActiveEntity(id, x, y, type.id, state, 0, -1, 0, idInDB, space.getID());
        entities.add(activeEntity);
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

    List<ActiveEntity> getEntities() {
        return entities;
    }

    SparseArray<List<ActiveEntity>> getInteractions() {
        return interactions;
    }

    public Space getSpace() {
        return space;
    }

    public ActiveEntity getEntityAt(float x, float y) {
        ActiveEntity requestedEntity = null;
        for (PersistentEntity ae : space.getPersistentEntities()) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }
}
