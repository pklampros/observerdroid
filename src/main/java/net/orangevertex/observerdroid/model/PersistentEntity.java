package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * This class describes entities that are persistent across the observation
 */
public class PersistentEntity extends ActiveEntity {

    private boolean isVisible;

    public PersistentEntity(int id, float posX, float posY, int typeID) {
        this(id, posX, posY, typeID, null);
    }

    private PersistentEntity(int id, float posX, float posY, int typeID, Integer stateID) {
        setPrimaryID(id);
        setX(posX);
        setY(posY);
        setTypeFromTypeID(typeID);
        isVisible = true;
        if (null == stateID) {
            setStateTo(type.getPlaceHolderState().first);
        } else {
            setStateTo(stateID);
        }
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean isVisible) {
        this.isVisible = isVisible;
    }
}
