package net.orangevertex.observerdroid.model;

/**
 * A trace snapshot is a snapshot that contains a set of traces for a specific day/time/floor
 * Created by Petros Koutsolampros on 21/03/2017.
 */
public class TraceSnapshot extends Snapshot {
    public TraceSnapshot(int idInDB, Space space, int day, int round) {
        super(idInDB, space, day, round);
    }
}
