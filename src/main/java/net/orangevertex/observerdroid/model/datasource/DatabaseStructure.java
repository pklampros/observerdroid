package net.orangevertex.observerdroid.model.datasource;

import java.util.Arrays;
import java.util.List;

/**
 * A mapping of the database tables to type safe objects
 * Created by Petros Koutsolampros on 23/02/2017.
 */
final class DatabaseStructure {

    enum Column {
        SNAPSHOT_ACTIVITY_ENTITIES_ID("snapshot_activity_entity_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID("persistent_id", "INTEGER"),
        SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID("snapshot_id", "INTEGER NOT NULL"),
        SNAPSHOT_ACTIVITY_ENTITIES_TYPE("activity_type_id", "INTEGER NOT NULL"),
        SNAPSHOT_ACTIVITY_ENTITIES_STATE("state", "INTEGER NOT NULL"),
        SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT("flag_bit", "INTEGER"),
        SNAPSHOT_ACTIVITY_ENTITIES_ANGLE("angle", "REAL"),
        SNAPSHOT_ACTIVITY_ENTITIES_POS_X("pos_x", "REAL"),
        SNAPSHOT_ACTIVITY_ENTITIES_POS_Y("pos_y", "REAL"),
        SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP("timestamp", "BIGINT NOT NULL"),
        SNAPSHOT_ACTIVITY_ENTITIES_USER_COMMENT("user_comment", "TEXT"),
        SNAPSHOT_ACTIVITY_ENTITIES_SYSTEM_COMMENT("system_comment", "TEXT"),

        COLLECTIONS_ID("collection_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        COLLECTIONS_SNAPSHOT_ID("snapshot_id", "INTEGER"),
        COLLECTIONS_TYPE("type", "INTEGER"),

        COLLECTION_TYPES_ID("collection_type_id", "INTEGER PRIMARY KEY"),
        COLLECTION_TYPES_NAME("name", "TEXT NOT NULL"),

        COLLECTION_ENTITIES_INTERACTION_ID("collection_id", "INTEGER NOT NULL"),
        COLLECTION_ENTITIES_ENTITY_ID("entity_id", "INTEGER NOT NULL"),

        SPACES_ID("space_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        SPACES_ALIAS("alias", "TEXT"),
        SPACES_SPACE_NAME("space_name", "TEXT"),
        SPACES_FLOOR_NAME("floor_name", "TEXT"),
        SPACES_BUILDING_NAME("building_name", "TEXT"),
        SPACES_DISPLAY_ORDER("display_order", "INTEGER"),

        PERSISTENT_ENTITIES_ID("persistent_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        PERSISTENT_ENTITIES_ORIGINAL_ID("original_id", "INTEGER"),
        PERSISTENT_ENTITIES_SPACE_ID("space_id", "INTEGER"),
        PERSISTENT_ENTITIES_TYPE("entity_type_id", "INTEGER"),
        PERSISTENT_ENTITIES_STATE("state", "INTEGER"),
        PERSISTENT_ENTITIES_ANGLE("angle", "REAL"),
        PERSISTENT_ENTITIES_POS_X("pos_x", "REAL"),
        PERSISTENT_ENTITIES_POS_Y("pos_y", "REAL"),

        SNAPSHOTS_ID("snapshot_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        SNAPSHOTS_DAY_ID("day_id", "INTEGER"),
        SNAPSHOTS_ROUND_ID("round_id", "INTEGER"),
        SNAPSHOTS_SPACE_ID("space_id", "INTEGER"),
        SNAPSHOTS_START_TIMESTAMP("start_timestamp", "BIGINT"),
        SNAPSHOTS_END_TIMESTAMP("end_timestamp", "BIGINT"),

        ACTIVITY_ENTITY_FLAGS_ID("flag_id", "INTEGER PRIMARY KEY"),
        ACTIVITY_ENTITY_FLAGS_DESCRIPTION("description", "TEXT"),

        ACTIVITY_ENTITY_TYPES_ID("activity_type_id", "INTEGER PRIMARY KEY"),
        ACTIVITY_ENTITY_TYPES_NAME("name", "TEXT NOT NULL"),
        ACTIVITY_ENTITY_TYPES_SIZE("size", "REAL NOT NULL"),
        ACTIVITY_ENTITY_TYPES_IS_DEFAULT_TYPE("is_default_type", "INTEGER NOT NULL"),

        ACTIVITY_ENTITY_TYPE_STATES_ID("activity_entity_type_state_id", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID("activity_entity_type_id", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_STATE_NAME("activity_entity_state", "TEXT"),
        ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_TYPE_STATE("is_default_type_state", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_INTERACT_TYPE_STATE("is_default_interact_type_state", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_STATE_ORDER("state_order", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_CAN_INTERACT("can_interact", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_COLOR("color", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_IS_PLACEHOLDER_STATE("is_placeholder_state", "INTEGER NOT NULL"),
        ACTIVITY_ENTITY_TYPE_STATES_IN_ROTATION("in_rotation", "INTEGER NOT NULL"),

        LINE_STRINGS_ID("line_string_id", "INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL"),
        LINE_STRINGS_SPACE_ID("space_id", "INTEGER NOT NULL"),

        LINE_STRING_VERTICES_LINE_STRING_ID("line_string_id", "INTEGER NOT NULL"),
        LINE_STRING_VERTICES_INDEX("idx", "INTEGER NOT NULL"),
        LINE_STRING_VERTICES_POS_X("pos_x", "REAL NOT NULL"),
        LINE_STRING_VERTICES_POS_Y("pos_y", "REAL NOT NULL"),

        SNAPSHOT_TRACES_ID("snapshot_trace_id", "INTEGER PRIMARY KEY AUTOINCREMENT"),
        SNAPSHOT_TRACES_SNAPSHOT_ID("snapshot_id", "INTEGER NOT NULL"),
        SNAPSHOT_TRACES_TYPE("trace_type_id", "INTEGER NOT NULL"),
        SNAPSHOT_TRACES_USER_COMMENT("user_comment", "TEXT"),
        SNAPSHOT_TRACES_SYSTEM_COMMENT("system_comment", "TEXT"),
        SNAPSHOT_TRACES_EXTENDS_TRACE_ID("extends_trace_id", "INTEGER"),

        TRACE_VERTICES_VERTEX_ID("trace_vertex_id", "INTEGER PRIMARY KEY AUTOINCREMENT"),
        TRACE_VERTICES_TRACE_ID("snapshot_trace_id", "INTEGER NOT NULL"),
        TRACE_VERTICES_POS_X("pos_x", "REAL NOT NULL"),
        TRACE_VERTICES_POS_Y("pos_y", "REAL NOT NULL"),
        TRACE_VERTICES_TIMESTAMP("timestamp", "BIGINT NOT NULL"),
        TRACE_VERTICES_STATE("state", "INTEGER"),

        TRACE_TYPES_ID("trace_type_id", "INTEGER PRIMARY KEY"),
        TRACE_TYPES_NAME("name", "TEXT NOT NULL"),
        TRACE_TYPES_FADE_AFTER_MILLIS("fade_after_millis", "INTEGER NOT NULL");

        private final String name, type;

        Column(String name, String type) {
            this.name = name;
            this.type = type;
        }

        String getName() {
            return name;
        }

        String getType() {
            return type;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    enum Table {
        SNAPSHOT_ACTIVITY_ENTITIES("snapshot_activity_entities",
                Column.SNAPSHOT_ACTIVITY_ENTITIES_ID,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_PERSISTENT_ID,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_SNAPSHOT_ID,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_TYPE,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_STATE,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_FLAG_BIT,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_ANGLE,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_X,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_POS_Y,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_TIMESTAMP,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_USER_COMMENT,
                Column.SNAPSHOT_ACTIVITY_ENTITIES_SYSTEM_COMMENT),
        COLLECTIONS("collections",
                Column.COLLECTIONS_ID,
                Column.COLLECTIONS_SNAPSHOT_ID,
                Column.COLLECTIONS_TYPE),
        COLLECTION_TYPES("collection_types",
                Column.COLLECTION_TYPES_ID,
                Column.COLLECTION_TYPES_NAME),
        COLLECTION_ENTITIES("collection_entities",
                Column.COLLECTION_ENTITIES_INTERACTION_ID,
                Column.COLLECTION_ENTITIES_ENTITY_ID),
        SPACES("spaces",
                Column.SPACES_ID,
                Column.SPACES_ALIAS,
                Column.SPACES_SPACE_NAME,
                Column.SPACES_FLOOR_NAME,
                Column.SPACES_BUILDING_NAME,
                Column.SPACES_DISPLAY_ORDER),
        PERSISTENT_ENTITIES("persistent_entities",
                Column.PERSISTENT_ENTITIES_ID,
                Column.PERSISTENT_ENTITIES_ORIGINAL_ID,
                Column.PERSISTENT_ENTITIES_SPACE_ID,
                Column.PERSISTENT_ENTITIES_TYPE,
                Column.PERSISTENT_ENTITIES_STATE,
                Column.PERSISTENT_ENTITIES_ANGLE,
                Column.PERSISTENT_ENTITIES_POS_X,
                Column.PERSISTENT_ENTITIES_POS_Y),
        SNAPSHOTS("snapshots",
                Column.SNAPSHOTS_ID,
                Column.SNAPSHOTS_DAY_ID,
                Column.SNAPSHOTS_ROUND_ID,
                Column.SNAPSHOTS_SPACE_ID,
                Column.SNAPSHOTS_START_TIMESTAMP,
                Column.SNAPSHOTS_END_TIMESTAMP),
        ACTIVITY_ENTITY_FLAGS("activity_entity_flags",
                Column.ACTIVITY_ENTITY_FLAGS_ID,
                Column.ACTIVITY_ENTITY_FLAGS_DESCRIPTION),
        ACTIVITY_ENTITY_TYPES("activity_entity_types",
                Column.ACTIVITY_ENTITY_TYPES_ID,
                Column.ACTIVITY_ENTITY_TYPES_NAME,
                Column.ACTIVITY_ENTITY_TYPES_SIZE,
                Column.ACTIVITY_ENTITY_TYPES_IS_DEFAULT_TYPE),
        ACTIVITY_ENTITY_TYPE_STATES("activity_entity_type_states",
                Column.ACTIVITY_ENTITY_TYPE_STATES_ID,
                Column.ACTIVITY_ENTITY_TYPE_STATES_TYPE_ID,
                Column.ACTIVITY_ENTITY_TYPE_STATES_STATE_NAME,
                Column.ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_TYPE_STATE,
                Column.ACTIVITY_ENTITY_TYPE_STATES_IS_DEFAULT_INTERACT_TYPE_STATE,
                Column.ACTIVITY_ENTITY_TYPE_STATES_STATE_ORDER,
                Column.ACTIVITY_ENTITY_TYPE_STATES_CAN_INTERACT,
                Column.ACTIVITY_ENTITY_TYPE_STATES_COLOR,
                Column.ACTIVITY_ENTITY_TYPE_STATES_IS_PLACEHOLDER_STATE,
                Column.ACTIVITY_ENTITY_TYPE_STATES_IN_ROTATION),
        LINE_STRINGS("line_strings",
                Column.LINE_STRINGS_ID,
                Column.LINE_STRINGS_SPACE_ID),
        LINE_STRING_VERTICES("line_string_vertices",
                Column.LINE_STRING_VERTICES_LINE_STRING_ID,
                Column.LINE_STRING_VERTICES_INDEX,
                Column.LINE_STRING_VERTICES_POS_X,
                Column.LINE_STRING_VERTICES_POS_Y),
        SNAPSHOT_TRACES("snapshot_traces",
                Column.SNAPSHOT_TRACES_ID,
                Column.SNAPSHOT_TRACES_SNAPSHOT_ID,
                Column.SNAPSHOT_TRACES_TYPE,
                Column.SNAPSHOT_TRACES_USER_COMMENT,
                Column.SNAPSHOT_TRACES_SYSTEM_COMMENT,
                Column.SNAPSHOT_TRACES_EXTENDS_TRACE_ID),
        TRACE_VERTICES("trace_vertices",
                Column.TRACE_VERTICES_TRACE_ID,
                Column.TRACE_VERTICES_VERTEX_ID,
                Column.TRACE_VERTICES_POS_X,
                Column.TRACE_VERTICES_POS_Y,
                Column.TRACE_VERTICES_TIMESTAMP,
                Column.TRACE_VERTICES_STATE),
        TRACE_TYPES("trace_types",
                Column.TRACE_TYPES_ID,
                Column.TRACE_TYPES_NAME,
                Column.TRACE_TYPES_FADE_AFTER_MILLIS);

        private final String name;
        private final List<Column> columns;
        private String[] columnStrings;
        private String queryStatement;

        Table(String name, Column... columns) {
            this.name = name;
            this.columns = Arrays.asList(columns);
        }

        String[] getColumnStrings() {
            if (null == columnStrings) {
                columnStrings = new String[columns.size()];
                for (int i = 0; i < columns.size(); i++) {
                    columnStrings[i] = columns.get(i).toString();
                }
            }
            return columnStrings;
        }

        int getColumnIndex(Column column) {
            return columns.indexOf(column);
        }

        String getAllColumnQueryStatement() {
            if (null == queryStatement) {
                queryStatement = "SELECT ";
                for (Column column : columns) {
                    if (column != columns.get(0)) {
                        queryStatement += ", ";
                    }
                    queryStatement += column.name + " " + column.type;
                }
                queryStatement += " FROM " + name;
            }
            return queryStatement;
        }

        @Override
        public String toString() {
            return name;
        }

        String getCreateStatement() {
            StringBuilder DATABASE_CREATE = new StringBuilder("CREATE TABLE "
                    + name + "( ");
            for (DatabaseStructure.Column column : columns) {
                if (column != columns.get(0)) {
                    DATABASE_CREATE.append(", ");
                }
                DATABASE_CREATE.append(column.getName()).append(" ").append(column.getType());
            }
            DATABASE_CREATE.append(")");
            return DATABASE_CREATE.toString();
        }

        String getDeleteStatement() {
            return "DROP TABLE IF EXISTS " + name;
        }
    }
}
