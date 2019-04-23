package net.orangevertex.observerdroid.model;

import android.util.Pair;
import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

import java.util.List;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * An active entity is the main resource captured through the observation app and
 * it may include people, seats (occupied, unoccupied), and other objects that are
 * essentially points in space
 */
public class ActiveEntity {
//        public static final float activeEntityRadius = 0.225f * 1000;
    public static final float activeEntityRadius = 0.0225f;
    private static final float touchFactor = 2;
    private float x;
    private float y;
    private Integer idInDB = null;
    private float a;
    private int primaryID;
    private String comment;
    private int flagBit;
    private ActiveEntityType type;
    private Pair<Integer, ActiveEntityTypeState> currState = null;
    private long timestamp;
    private String[] primaryIDAsStringArray;
    private boolean isHovered;
    private int collectionID = -1;

    public ActiveEntity() {
    }

    ActiveEntity(int primaryID, Integer idInDB, ActiveEntityType type) {
        this.setPrimaryID(primaryID);
        this.setIdInDB(idInDB);
        setType(type);
    }

    public static float getTouchFactor() {
        return touchFactor;
    }

    public float[] getColour() {
        return currState.second.colour;
    }

    public void setStateTo(int stateID) {
        currState = type.getStateByID(stateID);
    }

    private void setType(ActiveEntityType type) {
        this.type = type;
        currState = type.getDefaultState();
    }

    public void setTypeFromTypeID(int typeID) {
        this.type = Observation.INSTANCE.getActiveEntityTypeFromID(typeID);
    }

    public int getTypeID() {
        return type.getID();
    }

    public void setNextState() {
        currState = type.getNextState(currState.first);
        if (!currState.second.canInteract) removeFromInteractions();
        ActiveEntityDataSource.INSTANCE.updateEntity(this);
    }

    public void removeFromInteractions() {
//        for (int i = 0; i < interactions.size(); i++) {
//            int key = interactions.keyAt(i);
//            List<ActiveEntity> interaction = interactions.get(key);
//            if (interaction.contains(e)) {
//                interaction.remove(e);
//                ActiveEntityDataSource.INSTANCE.updateEntityInteraction(e.getPrimaryIDAsStringArray(), -1);
//                if (interaction.size() == 1) {
//                    ActiveEntityDataSource.INSTANCE.updateEntityInteraction(interaction.get(0).getPrimaryIDAsStringArray(), -1);
//                    interactions.remove(key);
//                }
//            }
//        }
    }

    public void setFlagBit(int flagBit) {
        this.flagBit = flagBit;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String[] getPrimaryIDAsStringArray() {
        if (null == primaryIDAsStringArray) {
            primaryIDAsStringArray = new String[]{String.valueOf(getPrimaryID())};
        }
        return primaryIDAsStringArray;
    }

    public Integer getIdInDB() {
        return idInDB;
    }

    public void setIdInDB(Integer idInDB) {
        this.idInDB = idInDB;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getA() {
        return a;
    }

    public void setA(float a) {
        this.a = a;
    }

    public int getPrimaryID() {
        return primaryID;
    }

    public void setPrimaryID(int primaryID) {
        this.primaryID = primaryID;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isAtPoint(float x, float y) {
//        System.out.println(x + " " + y + ", " + this.x + " " + this.y);
        return this.x - activeEntityRadius * touchFactor < x && x < this.x + activeEntityRadius * touchFactor
                && this.y - activeEntityRadius * touchFactor < y && y < this.y + activeEntityRadius * touchFactor;

    }

    public int getCurrStateID() {
        return currState.second.ID;
    }

    public void setCollectionID(int collectionID) {
        this.collectionID = collectionID;
    }

    public int getCollectionID() {
        return collectionID;
    }
}