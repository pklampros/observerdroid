package net.orangevertex.observerdroid.model.datasource;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import net.orangevertex.observerdroid.model.ActiveEntityType;
import net.orangevertex.observerdroid.model.ActiveEntityTypeState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Column.*;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table.ACTIVITY_ENTITY_TYPES;
import static net.orangevertex.observerdroid.model.datasource.DatabaseStructure.Table.ACTIVITY_ENTITY_TYPE_STATES;

/**
 * Meant to request from the database anything that relates to the overall
 * observation and not to a particular snapshot, space or entity
 * Created by Petros Koutsolampros on 2019-04-22.
 */
public class ObservationDataSource {
    public static ObservationDataSource INSTANCE;
    private SQLiteDatabase database;

    private ObservationDataSource(Database database) {
        this.database = database.getDatabase();
    }

    public static void createInstance(Database database) {
        if (null == INSTANCE) INSTANCE = new ObservationDataSource(database);
    }

    public int getTypeDefaultStateID(int typeID) {
        int defaultTypeState = 0;
        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPE_STATES.toString(),
                ACTIVITY_ENTITY_TYPE_STATES.getColumnStrings(),
                ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID.toString() + " = ? AND " +
                        ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_TYPE_STATE.toString() + " = ?",
                new String[]{String.valueOf(typeID), String.valueOf(1)},
                null, null, null)) {
            cursor.moveToFirst();
            if (!cursor.isAfterLast()) {
                defaultTypeState = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_ID
                        )
                );
            }
        }
        return defaultTypeState;
    }

    public int getTypeDefaultCollectionStateID(int typeID) {
        int defaultTypeCollectionState = 0;
        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPE_STATES.toString(),
                ACTIVITY_ENTITY_TYPE_STATES.getColumnStrings(),
                ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID.toString() + " = ? AND " +
                        ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_INTERACT_TYPE_STATE.toString() + " = ?",
                new String[]{String.valueOf(typeID), String.valueOf(1)},
                null, null, null)) {
            cursor.moveToFirst();
            if (!cursor.isAfterLast()) {
                defaultTypeCollectionState = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_ID
                        )
                );
            }
        }
        return defaultTypeCollectionState;
    }

    public int getTypePlaceholderStateID(int typeID) {
        int defaultTypePlaceholderState = 0;
        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPE_STATES.toString(),
                ACTIVITY_ENTITY_TYPE_STATES.getColumnStrings(),
                ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID.toString() + " = ? AND " +
                        ACTIVITY_ENTITY_TYPE_STATES_IS_PLACEHOLDER_STATE.toString() + " = ?",
                new String[]{String.valueOf(typeID), String.valueOf(1)},
                null, null, null)) {
            cursor.moveToFirst();
            if (!cursor.isAfterLast()) {
                defaultTypePlaceholderState = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_ID
                        )
                );
            }
        }
        return defaultTypePlaceholderState;
    }


    public List<ActiveEntityTypeState> getActiveEntityTypeStates(int typeID) {
        List<ActiveEntityTypeState> activeEntityTypeStates = new ArrayList<>();
        List<Integer> stateOrder = new ArrayList<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPE_STATES.toString(),
                ACTIVITY_ENTITY_TYPE_STATES.getColumnStrings(),
                ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID.toString() + " = ?",
                new String[]{String.valueOf(typeID)}, null, null, null)) {


            cursor.moveToFirst();

            while (!cursor.isAfterLast()) {
                int id = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_ID
                        )
                );
                String name = cursor.getString(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_STATE_NAME
                        )
                );
                int order = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_STATE_ORDER
                        )
                );
                String colour = cursor.getString(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_COLOR
                        )
                );
                boolean canInteract = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_CAN_INTERACT
                        )
                ) == 1;
                boolean inRotation = cursor.getInt(
                        ACTIVITY_ENTITY_TYPE_STATES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPE_STATES_IN_ROTATION
                        )
                ) == 1;
                int col = Color.parseColor(colour);
                float[] rgb = {
                        Color.red(col) / 255f,
                        Color.green(col) / 255f,
                        Color.blue(col) / 255f,
                        Color.alpha(col) / 255f
                };
                ActiveEntityTypeState activeEntityTypeState = new ActiveEntityTypeState(id, name, rgb, canInteract, inRotation);
                activeEntityTypeStates.add(activeEntityTypeState);
                stateOrder.add(order);
                cursor.moveToNext();
            }
        }
        return activeEntityTypeStates;
    }

    public Integer getDefaultActiveEntityType() {
        int defaultType = 0;
        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPES.toString(),
                ACTIVITY_ENTITY_TYPES.getColumnStrings(),
                ACTIVITY_ENTITY_TYPES_IS_DEFAULT_TYPE.toString() + " = ?",
                new String[]{String.valueOf(1)},
                null, null, null)) {
            cursor.moveToFirst();
            if (!cursor.isAfterLast()) {
                defaultType = cursor.getInt(
                        ACTIVITY_ENTITY_TYPES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPES_ID
                        )
                );
            }
        }
        return defaultType;
    }

    public Map<Integer, ActiveEntityType> getActiveEntityTypes() {
        Map<Integer, ActiveEntityType> activeEntityTypes = new HashMap<>();

        try (Cursor cursor = Database.INSTANCE.getDatabase().query(
                ACTIVITY_ENTITY_TYPES.toString(),
                ACTIVITY_ENTITY_TYPES.getColumnStrings(),
                null, null, null, null, null)) {


            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                int id = cursor.getInt(
                        ACTIVITY_ENTITY_TYPES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPES_ID
                        )
                );
                String name = cursor.getString(
                        ACTIVITY_ENTITY_TYPES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPES_NAME
                        )
                );
                float size = cursor.getFloat(
                        ACTIVITY_ENTITY_TYPES.getColumnIndex(
                                ACTIVITY_ENTITY_TYPES_SIZE
                        )
                );
                List<ActiveEntityTypeState> typeStates = getActiveEntityTypeStates(id);
                int defaultStateID = getTypeDefaultStateID(id);
                int defaultStateIdx = 0;
                int defaultCollectionStateID = getTypeDefaultCollectionStateID(id);
                int defaultCollectionStateIdx = 0;
                int placeholderStateID = getTypePlaceholderStateID(id);
                int placeholderStateIdx = 0;
                for (int i = 0; i < typeStates.size(); i++) {
                    if (typeStates.get(i).getID() == defaultStateID) {
                        defaultStateIdx = i;
                    }
                    if (typeStates.get(i).getID() == defaultCollectionStateID) {
                        defaultCollectionStateIdx = i;
                    }
                    if (typeStates.get(i).getID() == placeholderStateID) {
                        placeholderStateIdx = i;
                    }
                }

                ActiveEntityType activeEntityType = new ActiveEntityType(id, name, size, typeStates,
                        defaultStateIdx, defaultCollectionStateIdx, placeholderStateIdx);
                activeEntityTypes.put(id, activeEntityType);
                cursor.moveToNext();
            }
        }
        return activeEntityTypes;
    }
}
