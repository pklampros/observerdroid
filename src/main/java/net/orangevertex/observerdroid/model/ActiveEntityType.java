package net.orangevertex.observerdroid.model;

import java.util.List;

/**
 * Created by Petros Koutsolampros on 2019-04-13.
 */
public class ActiveEntityType {
    int id;
    String name;
    float radius;
    private List<ActiveEntityTypeState> states;
    private int defaultState;
    private int currState;

    ActiveEntityType(List<ActiveEntityTypeState> states) {
        this.states = states;
    }

    public void nextState() {
        currState = (currState + 1) % states.size();
    }

    public void prevState() {
        currState--;
        if (currState < 0) {
            currState = states.size() + currState;
        }
    }
}
