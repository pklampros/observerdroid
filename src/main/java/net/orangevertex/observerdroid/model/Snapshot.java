package net.orangevertex.observerdroid.model;

import android.text.format.DateFormat;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Created by Petros Koutsolampros on 21/03/2017.
 * A snapshot is a collection of observations
 */
public class Snapshot {
    public static Comparator<Round> roundComparator = new Comparator<Round>() {
        @Override
        public int compare(Round item1, Round item2) {
            return (int) (item1.snapshot.startTimestamp - item2.snapshot.startTimestamp);
        }
    };
    public static Comparator<Date> dateComparator = new Comparator<Date>() {
        @Override
        public int compare(Date item1, Date item2) {
            return (int) (item1.snapshot.startTimestamp - item2.snapshot.startTimestamp);
        }
    };
    private final int ID;
    private final Space space;
    private final int day;
    private final int round;
    private final long startTimestamp, endTimestamp;
    public boolean hasTraces;

    public Snapshot(int ID, Space space, int day, int round, long startTimestamp, long endTimestamp) {
        this.ID = ID;
        this.space = space;
        this.day = day;
        this.round = round;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
    }

    public Space getSpace() {
        return space;
    }

    public int getID() {
        return ID;
    }

    public long getStartTimestamp() {
        return startTimestamp;
    }

    public class Date {
        Snapshot snapshot;

        public Date() {
            this.snapshot = Snapshot.this;
        }

        public String getGUIString() {
            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(snapshot.startTimestamp);
            return DateFormat.format("dd-MM-yyyy", cal).toString();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Date))
                return false;
            return ((Date) o).getGUIString().equals(getGUIString());
        }

    }

    public class Round {
        Snapshot snapshot;

        public Round() {
            this.snapshot = Snapshot.this;
        }

        public String getGUIString() {
            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(snapshot.startTimestamp);
            return DateFormat.format("hh:mm", cal).toString();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Round))
                return false;
            return ((Round) o).getGUIString().equals(getGUIString());
        }
    }
}
