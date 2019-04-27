package net.orangevertex.observerdroid.model;

import android.util.Pair;

import java.util.List;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityType {
    private final int ID;
    private final String name;
    private final float size;
    private final List<ActiveEntityTypeState> states;
    private final int defaultStateIdx;
    private final int defaultCollectionStateIdx;
    private final int placeholderStateIdx;

    public ActiveEntityType(int ID, String name, float size, List<ActiveEntityTypeState> states,
                            int defaultStateIdx, int defaultCollectionStateIdx, int placeholderStateIdx) {
        this.ID = ID;
        this.name = name;
        this.size = size;
        this.states = states;
        this.defaultStateIdx = defaultStateIdx;
        this.defaultCollectionStateIdx = defaultCollectionStateIdx;
        this.placeholderStateIdx = placeholderStateIdx;
    }

    public Pair<Integer, ActiveEntityTypeState> getDefaultState() {
        return new Pair<>(defaultStateIdx, states.get(defaultStateIdx));
    }

    public Pair<Integer, ActiveEntityTypeState> getDefaultCollectionState() {
        return new Pair<>(defaultCollectionStateIdx, states.get(defaultCollectionStateIdx));
    }

    public Pair<Integer, ActiveEntityTypeState> getPlaceHolderState() {
        return new Pair<>(placeholderStateIdx, states.get(placeholderStateIdx));
    }

    public Pair<Integer, ActiveEntityTypeState> getStateByID(int stateID) {
        for (int i = 0; i < states.size(); i++) {
            ActiveEntityTypeState s = states.get(i);
            if (s.ID == stateID) {
                return new Pair<>(i, s);
            }
        }
        return new Pair<>(defaultStateIdx, states.get(defaultStateIdx));
    }

    public Pair<Integer, ActiveEntityTypeState> getNextState(int currState) {
        int newState = (currState + 1) % states.size();
        return new Pair<>(newState, states.get(newState));
    }

    public Pair<Integer, ActiveEntityTypeState> getPrevState(int currState) {
        int newState = currState - 1;
        if (newState < 0) {
            newState = states.size() + newState;
        }
        return new Pair<>(newState, states.get(newState));
    }

    public int getID() {
        return ID;
    }
}
