package net.orangevertex.observerdroid.model;

/**
 * Created by Petros Koutsolampros on 21/03/2017.
 * A snapshot is a collection of observations
 */
public class Snapshot {
    final Space space;
    final int idInDB, day, round;

    Snapshot(int idInDB, Space space, int day, int round) {
        this.idInDB = idInDB;
        this.space = space;
        this.day = day;
        this.round = round;
    }
}
