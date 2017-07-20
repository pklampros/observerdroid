package net.orangevertex.observerdroid.model;

/**
 * A Follow Snapshot contains trace observations where a person is followed for a specified amount of time
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class FollowSnapshot extends Snapshot {
    public FollowSnapshot(int idInDB, Space space, int day, int round, long startTimestamp, long endTimestamp) {
        super(idInDB, space, day, round, startTimestamp, endTimestamp);
    }
}
