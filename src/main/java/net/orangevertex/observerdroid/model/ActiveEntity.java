package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 16/02/2017.
 * An active entity is the main resource captured through the observation app and
 * it may include people, seats (occupied, unoccupied), and other objects that are
 * essentially points in space
 */
public class ActiveEntity {
    public static final float activeEntityRadius = 0.225f * 1000;
    private static final float touchFactor = 2;
    public float[] colour;
    int[] states = new int[]{0, 1, 2, 3};
    private float x;
    private float y;
    private Integer idInDB = null;
    private float a;
    private int primaryID;
    private String comment;
    private int state = 0, flagBit;
    private Type type = Type.PERSON;
    private long timestamp;
    private String[] primaryIDAsStringArray;
    private boolean isHovered;

    public ActiveEntity() {
        switch (state) {
            case 0:
                colour = new float[]{1f, 0f, 1f, 1f};
                break;
            case 1:
                colour = new float[]{1f, 0f, 0f, 1f};
                break;
            case 2:
                colour = new float[]{0f, 1f, 0f, 1f};
                break;
            case 3:
                colour = new float[]{0f, 0f, 1f, 1f};
                break;
        }
    }

    ActiveEntity(int primaryID, Integer idInDB, Type type) {
        this.setPrimaryID(primaryID);
        this.setIdInDB(idInDB);
        setType(type);
    }

    public static float getTouchFactor() {
        return touchFactor;
    }

//    void draw(PApplet parent, float scaleViewX, float scaleViewY) {
//        parent.stroke(0);
//        switch (state) {
//            case 0:
//                parent.noFill();
//                break;
//            case 1:
//                parent.fill(0, 255, 0);
//                break;
//            case 2:
//                parent.fill(255, 0, 0);
//                break;
//            case 3:
//                parent.fill(0, 0, 255);
//                break;
//        }
//        parent.ellipse(x * scaleViewX, y * scaleViewY, activeEntityRadius * 2 * Math.abs(scaleViewX), activeEntityRadius * 2 * Math.abs(scaleViewY));
//        if (type == Type.COMMENT_POINT) {
//            parent.fill(255, 255, 0);
//            parent.rect(x * scaleViewX - activeEntityRadius * 0.5f * Math.abs(scaleViewX),
//                    y * scaleViewY - activeEntityRadius * 0.5f * Math.abs(scaleViewY),
//                    activeEntityRadius * Math.abs(scaleViewX),
//                    activeEntityRadius * Math.abs(scaleViewY));
//        } else if (type == Type.SEAT) {
//            parent.line(x * scaleViewX - activeEntityRadius * 0.5f * Math.abs(scaleViewX),
//                    y * scaleViewY - activeEntityRadius * 0.5f * Math.abs(scaleViewY),
//                    x * scaleViewX + activeEntityRadius * 0.5f * Math.abs(scaleViewX),
//                    y * scaleViewY + activeEntityRadius * 0.5f * Math.abs(scaleViewY));
//            parent.line(x * scaleViewX + activeEntityRadius * 0.5f * Math.abs(scaleViewX),
//                    y * scaleViewY - activeEntityRadius * 0.5f * Math.abs(scaleViewY),
//                    x * scaleViewX - activeEntityRadius * 0.5f * Math.abs(scaleViewX),
//                    y * scaleViewY + activeEntityRadius * 0.5f * Math.abs(scaleViewY));
//        }
//    }

    public int getState() {
        return state;
    }

    public void setStateTo(int state) {
        this.state = state;
    }

    boolean isOfType(Type type) {
        return this.type == type;
    }

    private void setType(Type type) {
        this.type = type;
        if (type == Type.SEAT) states = new int[]{0, 1};
        else if (type == Type.COMMENT_POINT) states = new int[]{0};
    }

    public void setType(int typeID) {
        this.type = Type.fromID(typeID);
        if (this.type == Type.SEAT) states = new int[]{0, 1};
        else if (this.type == Type.COMMENT_POINT) states = new int[]{0};
    }

    public int getTypeID() {
        return type.ID;
    }

    public int getNextState() {
        return (state + 1) % states.length;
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

    public enum Type {
        ROUND_IS_EMPTY(-3), COMMENT_ROUND(-2), COMMENT_POINT(-1), PERSON(0), SEAT(1), OBJECT(2);
        final int ID;

        Type(int ID) {
            this.ID = ID;
        }

        static Type fromID(int ID) {
            for (Type t : Type.values())
                if (ID == t.ID)
                    return t;
            return null;
        }

        public int getID() {
            return ID;
        }
    }
}