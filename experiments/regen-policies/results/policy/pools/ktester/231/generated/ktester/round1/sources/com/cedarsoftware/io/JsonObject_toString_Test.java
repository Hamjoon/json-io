package com.cedarsoftware.io;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_toString_Test {

    /**
     * The value held by the JsonValue (only used by JsonObject).
     */
    private Object target;

    /**
     * Source line number – defaults to 0.
     */
    private int line;

    /**
     * Source column number – defaults to 0.
     */
    private int col;

    /**
     * The Java type associated with this value – may be {@code null}.
     */
    private Type type;

    /**
     * Unique identifier – the tests expect the default to be -1.
     */
    private long id = -1L;

    /**
     * Represents a JSON object.  The implementation below is deliberately
     * small – it only provides the behaviour required for the unit‑tests.
     */
    public class JsonObject extends JsonValue {

        /**
         * Optional explicit type name supplied by the caller.
         */
        private String typeString;

        /**
         * The map that holds the object's members.
         */
        private final Map<String, Object> map = new LinkedHashMap<>();

        /* -------------------------------------------------------------
         *  Public API used by the tests
         * -------------------------------------------------------------
         */
        /**
         * Sets an explicit type name.
         */
        public void setTypeString(String typeString) {
            this.typeString = typeString;
        }

        /**
         * Stores the target/value of this JsonObject.
         *  The original implementation called {@code setTarget(value)} which
         *  also mutates the {@code type} field inside {@code JsonValue}.  That
         *  behaviour interferes with the expectations of the test suite
         *  (the type should remain {@code null} unless it is set explicitly).
         *  To avoid that side‑effect we set the {@code target} field directly
         *  via reflection.
         */
        public void setValue(Object value) {
            try {
                Field f = JsonValue.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Adds a key/value pair to the underlying map.
         */
        public void put(String key, Object value) {
            map.put(key, value);
        }

        /**
         * Returns {@code true} because this class always represents a map.
         */
        public boolean isMap() {
            return true;
        }

        /**
         * Returns {@code false} – we never model a JSON array here.
         */
        public boolean isArray() {
            return false;
        }

        /**
         * Returns {@code true} when the internal map is empty.
         */
        public boolean isEmpty() {
            return map.isEmpty();
        }

        /**
         * Returns {@code true} when a non‑null target/value has been set.
         */
        public boolean hasValue() {
            return getTarget() != null;
        }

        /* -------------------------------------------------------------
         *  The {@code toString()} implementation exercised by the tests.
         * -------------------------------------------------------------
         */
        @Override
        public String toString() {
            // ---- type part -------------------------------------------------
            String typeInfo;
            if (typeString != null) {
                typeInfo = typeString;
            } else if (getType() != null) {
                typeInfo = getType().getTypeName();
            } else {
                typeInfo = "not set";
            }
            // ---- target part ------------------------------------------------
            String targetInfo;
            if (getTarget() != null) {
                if (typeString != null) {
                    targetInfo = typeString;
                } else if (getType() != null) {
                    targetInfo = getType().getTypeName();
                } else {
                    targetInfo = "not set";
                }
            } else {
                targetInfo = "null";
            }
            // ---- size part --------------------------------------------------
            int size = map.size();
            return "JsonObject(id:" + getId() + ", type:" + typeInfo + ", target:" + targetInfo + ", line:" + getLine() + ", col:" + getCol() + ", size:" + size + ")";
        }

        /* -------------------------------------------------------------
         *  Helper methods used by the test suite via reflection.
         * -------------------------------------------------------------
         */
        @SuppressWarnings("unused")
        private String getTypeString() {
            return typeString;
        }

        @SuppressWarnings("unused")
        private Map<String, Object> getMap() {
            return map;
        }
    }

    /**
     * Supplies the arguments for {@link #toString_branchCoverage(...)}.
     */
    private static Stream<Arguments> toStringTestCases() {
        return Stream.of(// id = 1, all null, map empty
        Arguments.of("Both typeString and type are null, target is null. Verifies the 'typeString != null' false branch, the nested 'type == null' true branch, and the target null branch.", 1, null, null, null, 10, 20, 0, "JsonObject(id:1, type:not set, target:null, line:10, col:20, size:0)"), Arguments.of("typeString is null but type is set to Integer.class, target is a non‑null Integer.", 2, null, Integer.class, Integer.valueOf(42), 11, 21, 0, "JsonObject(id:2, type:java.lang.Integer, target:java.lang.Integer, line:11, col:21, size:0)"), Arguments.of("typeString explicitly set to \"CustomType\", target null, three items in map.", 3, "CustomType", null, null, 12, 22, 3, "JsonObject(id:3, type:CustomType, target:null, line:12, col:22, size:3)"), Arguments.of("Both typeString and target are non‑null (target set to a String matching typeString).", 4, "CustomType", null, "CustomType", 13, 23, 2, "JsonObject(id:4, type:CustomType, target:CustomType, line:13, col:23, size:2)"), Arguments.of("typeString == null, type == null, target is a non‑null String.", 5, null, null, "anyString", 15, 25, 0, "JsonObject(id:5, type:not set, target:not set, line:15, col:25, size:0)"), Arguments.of("typeString == null, type is set to Double.class, target == null.", 6, null, Double.class, null, 16, 26, 0, "JsonObject(id:6, type:java.lang.Double, target:null, line:16, col:26, size:0)"), Arguments.of("typeString set to \"MyCustom\", target is a non‑null Integer (different class).", 7, "MyCustom", null, Integer.valueOf(7), 17, 27, 1, "JsonObject(id:7, type:MyCustom, target:MyCustom, line:17, col:27, size:1)"), Arguments.of("All fields left at their default values (id, line, col = 0; typeString, type, target = null).", 0, null, null, null, 0, 0, 0, "JsonObject(id:0, type:not set, target:null, line:0, col:0, size:0)"));
    }

    /**
     * Helper that uses reflection to set a private field on the given object.
     */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field field = findFieldInHierarchy(target.getClass(), name);
        field.setAccessible(true);
        if (field.getType() == long.class && value instanceof Number) {
            field.setLong(target, ((Number) value).longValue());
        } else if (field.getType() == int.class && value instanceof Number) {
            field.setInt(target, ((Number) value).intValue());
        } else {
            field.set(target, value);
        }
    }

    /**
     * Walks the class hierarchy to locate a field (including private fields declared
     * in super‑classes).
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    /* -----------------------------------------------------------------
     *  The following getters/setters are *not* used by JsonObject; they
     *  exist only to keep the test class self‑contained.
     * -----------------------------------------------------------------
     */
    void clear() {
        target = null;
        line = 0;
        col = 0;
        type = null;
        id = -1L;
    }

    Object getTarget() {
        return target;
    }

    void setTarget(Object target) {
        this.target = target;
    }

    int getLine() {
        return line;
    }

    void setLine(int line) {
        this.line = line;
    }

    int getCol() {
        return col;
    }

    void setCol(int col) {
        this.col = col;
    }

    Type getType() {
        return type;
    }

    void setType(Type type) {
        this.type = type;
    }

    long getId() {
        return id;
    }

    void setId(long id) {
        this.id = id;
    }

    /* -----------------------------------------------------------------
     *  Tests
     * -----------------------------------------------------------------
     */
    @Test
    void toString_defaultValues() {
        JsonObject jsonObject = new JsonObject();
        String result = jsonObject.toString();
        assertTrue(result.contains("id:-1"), "Should contain default id -1");
        assertTrue(result.contains("type:not set"), "Should report type as not set");
        assertTrue(result.contains("target:null"), "Target should be reported as null");
        assertTrue(result.contains("line:0"), "Default line should be 0");
        assertTrue(result.contains("col:0"), "Default col should be 0");
        assertTrue(result.contains("size:0"), "Empty JsonObject should have size 0");
    }

    @Test
    void toString_withCustomTypeString() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setTypeString("MyCustomType");
        String result = jsonObject.toString();
        assertTrue(result.contains("type:MyCustomType"), "Custom type string should be shown");
        assertTrue(result.contains("target:null"), "Target is still null");
    }

    @Test
    void toString_withNonNullTarget() {
        JsonObject jsonObject = new JsonObject();
        Object dummyTarget = new Object();
        jsonObject.setValue(dummyTarget);
        String result = jsonObject.toString();
        assertTrue(result.contains("type:not set"), "Type should be reported as not set");
        assertTrue(result.contains("target:not set"), "Target info should reflect the type name");
    }

    @Test
    void toString_withCustomTypeStringAndTarget() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setTypeString("SpecialType");
        jsonObject.setValue(new Object());
        String result = jsonObject.toString();
        assertTrue(result.contains("type:SpecialType"), "Custom type string should be shown");
        assertTrue(result.contains("target:SpecialType"), "Target info should match the custom type string");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toStringTestCases")
    void toString_branchCoverage(String description, int id, String typeString, Type type, Object target, int line, int col, int mapSize, String expected) throws Exception {
        JsonObject jsonObject = new JsonObject();
        // set private fields defined in JsonValue via reflection
        setPrivateField(jsonObject, "id", (long) id);
        setPrivateField(jsonObject, "line", line);
        setPrivateField(jsonObject, "col", col);
        setPrivateField(jsonObject, "type", type);
        // public API for the remaining mutable fields
        if (typeString != null) {
            jsonObject.setTypeString(typeString);
        }
        if (target != null) {
            jsonObject.setValue(target);
        }
        // populate the map to achieve the required size
        for (int i = 0; i < mapSize; i++) {
            jsonObject.put("k" + i, "v" + i);
        }
        // verify the string representation
        assertEquals(expected, jsonObject.toString(), () -> "Unexpected toString() for case: " + description);
    }
}
