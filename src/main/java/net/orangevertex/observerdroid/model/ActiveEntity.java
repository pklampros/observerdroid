package net.orangevertex.observerdroid.model;

import android.util.Pair;

import net.orangevertex.observerdroid.model.datasource.ActiveEntityDataSource;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * An active entity is the main resource captured through the observation app and
 * it may include people, seats (occupied, unoccupied), and other objects that are
 * essentially points in space
 */
public class ActiveEntity {
    public static final float activeEntityRadius = 0.225f * 1000;
    private static final float touchFactor = 2;
    public Thread entityOutOfCollectionFade;
    private float x;
    private float y;
    private Integer idInDB = null;
    private float a;
    private int primaryID;
    private String comment;
    private int flagBit;
    ActiveEntityType type;
    private Pair<Integer, ActiveEntityTypeState> currState = null;
    private long timestamp;
    private String[] primaryIDAsStringArray;
    private boolean isHovered;
    private int collectionID = -1;
    public boolean isHUDVisible = false;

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
    }

    public void updateInDB() {
        ActiveEntityDataSource.INSTANCE.updateEntity(this);
    }

    public void setFlagBit(int flagBit) {
        this.flagBit = flagBit;
    }

    public int getFlagBit() {
        return this.flagBit;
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
        return this.x - activeEntityRadius * touchFactor < x && x < this.x + activeEntityRadius * touchFactor
                && this.y - activeEntityRadius * touchFactor < y && y < this.y + activeEntityRadius * touchFactor;

    }

    public int getCurrStateID() {
        return currState.second.ID;
    }

    public int getCollectionID() {
        return collectionID;
    }

    public void setCollectionID(int collectionID) {
        this.collectionID = collectionID;
    }

    public boolean notCollectable() {
        return !currState.second.isCollectable;
    }

    public void setToDefaultCollectionState() {
        setStateTo(type.getDefaultCollectionState().first);
        updateInDB();
    }
}