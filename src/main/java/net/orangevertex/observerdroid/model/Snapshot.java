package net.orangevertex.observerdroid.model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Created by Petros Koutsolampros on 21/03/2017.
 * A snapshot is a collection of observations
 */
public class Snapshot {
    public final List<ActiveEntity> entities;
    private final int ID;
    private final Space space;
    private final int day;
    private final int round;
    private final long startTimestamp, endTimestamp;

    Snapshot(int ID, Space space, int day, int round, long startTimestamp, long endTimestamp) {
        this.ID = ID;
        this.space = space;
        this.day = day;
        this.round = round;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        entities = new CopyOnWriteArrayList<>();
    }

    public Space getSpace() {
        return space;
    }

    public int getID() {
        return ID;
    }

    public PersistentEntity getPersistentEntityAt(float x, float y) {
        PersistentEntity requestedEntity = null;
        for (PersistentEntity ae : getSpace().getPersistentEntities()) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }

    public ActiveEntity getEntityAt(float x, float y) {
        ActiveEntity requestedEntity = getPersistentEntityAt(x, y);
        for (ActiveEntity ae : entities) {
            if (ae.isAtPoint(x, y)) {
                requestedEntity = ae;
                break;
            }
        }
        return requestedEntity;
    }

    public boolean actionUp() {
        return false;
    }

    public boolean actionMove(float x, float y) {
        return false;
    }

    public boolean actionDown(float x, float y, int pointerCount) {
        return false;
    }

    public class Date {
        Snapshot snapshot;
    }
    public class Round {
        Snapshot snapshot;
    }
}
