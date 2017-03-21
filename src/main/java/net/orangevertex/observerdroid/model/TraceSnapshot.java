package net.orangevertex.observerdroid.model;

/**
 * A trace snapshot is a snapshot that contains a set of traces for a specific day/time/floor
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class TraceSnapshot extends Snapshot {
    private final float[][] colours = new float[][]{
            new float[]{0.345f, 0.549f, 0.494f, 1f}, //	88	140	126
            new float[]{0.549f, 0.275f, 0.275f, 1f}, //	140	70	70
            new float[]{0.949f, 0.682f, 0.447f, 1f}, //	242	174	114
            new float[]{0.851f, 0.392f, 0.349f, 1f}, //	217	100	89
            new float[]{0.322f, 0.361f, 0.502f, 1f}, //	82	92	128
            new float[]{0.549f, 0.357f, 0.471f, 1f}, //	140	91	120
            new float[]{0.808f, 0.596f, 0.384f, 1f}, //	206	152	98
            new float[]{0.259f, 0.349f, 0.380f, 1f}, //	66	89	97
            new float[]{0.000f, 0.502f, 1.000f, 1f}, //	0	128	255
            new float[]{0.176f, 0.376f, 0.016f, 1f}, //	45	96	4
            new float[]{0.000f, 0.000f, 0.784f, 1f}, //	0	0	200
            new float[]{0.067f, 0.537f, 0.051f, 1f}, //	17	137	13
            new float[]{0.784f, 0.000f, 0.000f, 1f}, //	200	0	0
            new float[]{0.329f, 0.161f, 0.161f, 1f}, //	84	41	41
            new float[]{0.000f, 0.784f, 0.000f, 1f}, //	0	200	0
            new float[]{0.502f, 0.110f, 0.000f, 1f}, //	128	28	0
    };
    private int currCol;
    private MovableEntity currentPathEntity;

    public TraceSnapshot(int idInDB, Space space, int day, int round) {
        super(idInDB, space, day, round);
    }

    public void createNewMovableEntityAt(float x, float y) {
        currentPathEntity = new MovableEntity(x, y, colours[currCol++ % colours.length].clone());
        entities.add(currentPathEntity);
        System.out.println("Creating new entity " + entities.size());
    }

    public void actionUp() {
        currentPathEntity = null;
    }

    public boolean actionMove(float x, float y) {
        if (null != currentPathEntity) {
            currentPathEntity.setX(x);
            currentPathEntity.setY(y);
            currentPathEntity.addToPath(x, y);
            return true;
        }
        return false;
    }
}
