package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_toString_Test {

    /* --------------------------------------------------------------------- */
    private static void setId(JsonObject obj, long id) throws Exception {
        Field f = JsonValue.class.getDeclaredField("id");
        f.setAccessible(true);
        f.setLong(obj, id);
    }

    private static void setLine(JsonObject obj, int line) throws Exception {
        Field f = JsonValue.class.getDeclaredField("line");
        f.setAccessible(true);
        f.setInt(obj, line);
    }

    private static void setCol(JsonObject obj, int col) throws Exception {
        Field f = JsonValue.class.getDeclaredField("col");
        f.setAccessible(true);
        f.setInt(obj, col);
    }

    private static void setType(JsonObject obj, Type type) throws Exception {
        Field f = JsonValue.class.getDeclaredField("type");
        f.setAccessible(true);
        f.set(obj, type);
    }

    private static void setTarget(JsonObject obj, Object target) throws Exception {
        Field f = JsonValue.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(obj, target);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1) type == null && target == null
        Arguments.of(1L, 10, 20, null, null, Collections.emptyMap(), "JsonObject(id:1, type:not set, target:null, line:10, col:20, size:0)"), // 2) type != null && target == null
        Arguments.of(2L, 11, 21, String.class, null, Collections.emptyMap(), "JsonObject(id:2, type:java.lang.String, target:null, line:11, col:21, size:0)"), // 3) type == null && target != null
        Arguments.of(3L, 12, 22, null, new Object(), Collections.emptyMap(), "JsonObject(id:3, type:not set, target:not set, line:12, col:22, size:0)"), // 4) type != null && target != null
        Arguments.of(4L, 13, 23, Integer.class, Integer.valueOf(42), Collections.emptyMap(), "JsonObject(id:4, type:java.lang.Integer, target:java.lang.Integer, line:13, col:23, size:0)"), // 5) both non‑null + two map entries
        Arguments.of(5L, 14, 24, Boolean.class, Boolean.TRUE, mapOf("a", 1, "b", 2), "JsonObject(id:5, type:java.lang.Boolean, target:java.lang.Boolean, line:14, col:24, size:2)"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> primitiveProvider() {
        return Stream.of(// 6) primitive type (int) with non‑null Integer target, one entry
        Arguments.of(6L, 0, 0, int.class, Integer.valueOf(99), mapOf("key", "value"), "JsonObject(id:6, type:int, target:int, line:0, col:0, size:1)"), // 7) type == null, target is an array, one entry, custom line/col
        Arguments.of(7L, 5, 5, null, new int[] { 1, 2, 3 }, mapOf("x", "y"), "JsonObject(id:7, type:not set, target:not set, line:5, col:5, size:1)"));
    }

    /* --------------------------------------------------------------------- */
    private static Map<Object, Object> mapOf(Object... keyVals) {
        if (keyVals.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required");
        }
        Map<Object, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put(keyVals[i], keyVals[i + 1]);
        }
        return map;
    }

    /**
     * Verify the string representation when a {@code JsonObject} is created with
     * all fields left at their default values.
     */
    @Test
    void toString_defaultValues() {
        JsonObject obj = new JsonObject();
        String s = obj.toString();
        // Expected defaults (based on the implementation of JsonObject)
        assertTrue(s.contains("id:-1"), "id should be -1");
        assertTrue(s.contains("type:not set"), "type should be reported as not set");
        assertTrue(s.contains("target:null"), "target should be reported as null");
        assertTrue(s.contains("size:0"), "size should be 0 for an empty object");
    }

    /**
     * Verify the string representation when both the Java type and the target
     * value are supplied.  In this situation the {@code targetInfo} part of the
     * output should show the type name rather than the literal {@code null}.
     */
    @Test
    void toString_withTypeAndTarget() {
        JsonObject obj = new JsonObject();
        // Public API – set the Java type and a non‑null target value
        obj.setJavaType(String.class);
        obj.setValue("hello world");
        String s = obj.toString();
        // "java.lang.String"
        String expectedTypeName = String.class.getTypeName();
        assertTrue(s.contains("type:" + expectedTypeName), "type should be the fully qualified name of String");
        assertTrue(s.contains("target:" + expectedTypeName), "targetInfo should echo the type name when target is non‑null");
        // size remains 0 because we have not added any map entries
        assertTrue(s.contains("size:0"), "size should still be 0");
    }

    /**
     * Verify the string representation when the object represents an array.
     * Setting items changes the reported size; the type and target remain
     * unset, so they should be rendered as in the default case.
     */
    @Test
    void toString_withArrayItems() {
        JsonObject obj = new JsonObject();
        // Populate the object as an array – this also influences {@code size()}
        obj.setItems(new Object[] { "first", "second", "third" });
        String s = obj.toString();
        // The size should now reflect the number of items supplied
        assertTrue(s.contains("size:3"), "size should reflect the number of array items");
        // Type and target are still default
        assertTrue(s.contains("type:not set"), "type should still be reported as not set");
        assertTrue(s.contains("target:null"), "target should still be reported as null");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("branchCoverageProvider")
    void toString_branchCoverage(long id, int line, int col, Type type, Object target, Map<Object, Object> entries, String expected) throws Exception {
        JsonObject obj = new JsonObject();
        // set inherited fields
        setId(obj, id);
        setLine(obj, line);
        setCol(obj, col);
        setType(obj, type);
        setTarget(obj, target);
        // populate map entries (if any)
        entries.forEach(obj::put);
        assertEquals(expected, obj.toString(), () -> "Unexpected toString() for id=" + id);
    }

    @ParameterizedTest(name = "[{index}] primitive case")
    @MethodSource("primitiveProvider")
    void toString_primitiveHandling(long id, int line, int col, Type type, Object target, Map<Object, Object> entries, String expected) throws Exception {
        JsonObject obj = new JsonObject();
        setId(obj, id);
        setLine(obj, line);
        setCol(obj, col);
        setType(obj, type);
        setTarget(obj, target);
        entries.forEach(obj::put);
        assertEquals(expected, obj.toString(), () -> "Unexpected toString() for primitive handling case id=" + id);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toString_nullBackingMap_throwsNPE() throws Exception {
        JsonObject obj = new JsonObject();
        // Populate the object a little so that size() will try to access the map
        obj.put("k", "v");
        // Find the (presumably) private field that stores the map and null it.
        Field mapField = Arrays.stream(JsonObject.class.getDeclaredFields()).filter(f -> Map.class.isAssignableFrom(f.getType())).findFirst().orElseThrow(() -> new IllegalStateException("Unable to locate backing map field"));
        mapField.setAccessible(true);
        mapField.set(obj, null);
        // The call to toString() should now throw NPE because size() dereferences the null map.
        assertThrows(NullPointerException.class, obj::toString, "Expected NullPointerException when backing map is null");
    }
}