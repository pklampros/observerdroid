package net.orangevertex.observerdroid.model;

import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityType {
    private final int ID;
    private final String name;
    private final float size;
    private final List<ActiveEntityTypeState> states;
    private final List<ActiveEntityTypeState> statesInRotationOrdered;
    private final int defaultStateIdx;
    private final int defaultCollectionStateIdx;
    private final int placeholderStateIdx;

    public ActiveEntityType(int ID, String name, float size, List<ActiveEntityTypeState> states,
                            int defaultStateIdx, int defaultCollectionStateIdx, int placeholderStateIdx) {
        this.ID = ID;
        this.name = name;
        this.size = size;
        this.states = states;
        this.statesInRotationOrdered = new ArrayList<>();
        for (ActiveEntityTypeState state : states) {
            if (state.inRotation) {
                this.statesInRotationOrdered.add(state);
            }
        }
        Collections.sort(this.statesInRotationOrdered, new Comparator<ActiveEntityTypeState>() {
                    @Override
                    public int compare(ActiveEntityTypeState ets1, ActiveEntityTypeState ets2) {
                        return ets1.order - ets2.order;
                    }
                }
        );

        this.defaultStateIdx = this.states.indexOf(states.get(defaultStateIdx));
        this.defaultCollectionStateIdx = this.states.indexOf(states.get(defaultCollectionStateIdx));
        this.placeholderStateIdx = this.states.indexOf(states.get(placeholderStateIdx));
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

    public Pair<Integer, ActiveEntityTypeState> getNextState(int currStateIdx) {
        ActiveEntityTypeState currState = states.get(currStateIdx);
        int inRotationOrderedIdx = statesInRotationOrdered.indexOf(currState);
        if (inRotationOrderedIdx == -1) {
            ActiveEntityTypeState nextState = statesInRotationOrdered.get(0);
            return new Pair<>(states.indexOf(nextState), nextState);
        }
        int newStateIdx = (inRotationOrderedIdx + 1) % statesInRotationOrdered.size();
        ActiveEntityTypeState nextState = statesInRotationOrdered.get(newStateIdx);
        return new Pair<>(states.indexOf(nextState), nextState);
    }

    public Pair<Integer, ActiveEntityTypeState> getPrevState(int currState) {
        int newState = currState - 1;
        if (newState < 0) {
            newState = statesInRotationOrdered.size() + newState;
        }
        return new Pair<>(newState, statesInRotationOrdered.get(newState));
    }

    public int getID() {
        return ID;
    }
}
