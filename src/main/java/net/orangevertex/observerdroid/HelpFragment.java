package net.orangevertex.observerdroid;

/**
 * Created by Petros Koutsolampros on 18/09/2020.
 */

import android.app.Fragment;
import android.os.Bundle;
import android.widget.ExpandableListView;
import android.widget.SimpleExpandableListAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HelpFragment extends Fragment {

    private static final String NAME = "NAME";

    private SimpleExpandableListAdapter mAdapter;
    ExpandableListView simpleExpandableListView;
    // string arrays for group and child items
    private String questionItems[] = {
            "How do I remove a person from an interaction?",
            "How do I erase an existing interaction"
    };
    private String[][] answerItems = {
            {"To remove a person from an interaction tap to change " +
                    "their state until they are at a non-interactive state (i.e. empty) and" +
                    "they will be removed after a few seconds"},
            {"To erase an interaction all the people in it must be set to a non-interactive " +
                    "state (i.e. empty) and the interaction will be erased after a few seconds"}
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getActivity().setContentView(R.layout.help_screen);
        //  initiate the expandable list view
        simpleExpandableListView = (ExpandableListView) getActivity().findViewById(R.id.faqList);
        // create lists for group and child items
        List<Map<String, String>> groupData = new ArrayList<Map<String, String>>();
        List<List<Map<String, String>>> childData = new ArrayList<List<Map<String, String>>>();
        // add data in group and child list
        for (int i = 0; i < questionItems.length; i++) {
            Map<String, String> curGroupMap = new HashMap<String, String>();
            groupData.add(curGroupMap);
            curGroupMap.put(NAME, questionItems[i]);

            List<Map<String, String>> children = new ArrayList<Map<String, String>>();
            for (int j = 0; j < answerItems[i].length; j++) {
                Map<String, String> curChildMap = new HashMap<String, String>();
                children.add(curChildMap);
                curChildMap.put(NAME, answerItems[i][j]);
            }
            childData.add(children);
        }

        String groupFrom[] = {NAME};
        int groupTo[] = {R.id.help_question_text};
        String childFrom[] = {NAME};
        int childTo[] = {R.id.help_answer_text};

        mAdapter = new SimpleExpandableListAdapter(getActivity(), groupData,
                R.layout.help_question,
                groupFrom, groupTo,
                childData, R.layout.help_answer,
                childFrom, childTo);
        simpleExpandableListView.setAdapter(mAdapter);

    }
}



