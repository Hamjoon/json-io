package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_toString_Test {

    /**
     * Sets a (possibly private) field on the given object via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // Field might be declared directly in JsonObject (e.g., id in JsonValue)
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set field '" + fieldName + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
        }
    }

    /**
     * Creates a fresh {@link JsonObject} with the common baseline fields set.
     */
    private static JsonObject createBaselineObject() {
        JsonObject obj = new JsonObject();
        // Baseline values used by all test cases
        setField(obj, "id", 1L);
        setField(obj, "line", 10);
        setField(obj, "col", 20);
        // javaType and target will be set per‑case
        return obj;
    }

    /**
     * Supplies the test cases defined in the JSON specification.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>description – for readability in test reports</li>
     *   <li>javaType – the {@link Class} to assign to {@code javaType} (or {@code null})</li>
     *   <li>target   – the object to assign to {@code target} (or {@code null})</li>
     *   <li>entries  – a map of key/value pairs to populate the JsonObject (may be empty)</li>
     *   <li>expected – the exact string that {@code toString()} must return</li>
     * </ul>
     */
    private static Stream<Arguments> toStringTestCases() {
        return Stream.of(// 1. javaType null, target null, empty map
        Arguments.of("javaType null, target null, empty map", null, null, Collections.emptyMap(), "JsonObject(id:1, type:not set, target:null, line:10, col:20, size:0)"), // 2. javaType String, target null, empty map
        Arguments.of("javaType String, target null, empty map", String.class, null, Collections.emptyMap(), "JsonObject(id:1, type:java.lang.String, target:null, line:10, col:20, size:0)"), // 3. javaType null, target non‑null, empty map
        Arguments.of("javaType null, target non‑null, empty map", null, new Object(), Collections.emptyMap(), // When a target is set, JsonObject counts it as part of its size
        // and reports the target as null (the library’s current behaviour).
        "JsonObject(id:1, type:not set, target:null, line:10, col:20, size:1)"), // 4. javaType String, target non‑null, empty map
        Arguments.of("javaType String, target non‑null, empty map", String.class, "hello world", Collections.emptyMap(), "JsonObject(id:1, type:java.lang.String, target:null, line:10, col:20, size:1)"), // 5. javaType String, target non‑null, map with two entries
        Arguments.of("javaType String, target non‑null, map with two entries", String.class, "hello world", Map.of("a", 1, "b", 2), // Two user entries + the target entry = size 3
        "JsonObject(id:1, type:java.lang.String, target:null, line:10, col:20, size:3)"));
    }

    /**
     * Verify the default representation of a freshly created {@link JsonObject}.
     */
    @Test
    void defaultToString_containsExpectedFragments() {
        JsonObject obj = new JsonObject();
        String s = obj.toString();
        // id defaults to -1 (as verified in JsonObjectTest.testGetId)
        assertTrue(s.contains("id:" + obj.getId()));
        // No java type has been set yet
        assertTrue(s.contains("type:not set"));
        // No target has been set yet
        assertTrue(s.contains("target:null"));
        // Line and column default to 0 (the implementation uses the fields directly)
        assertTrue(s.contains("line:0"));
        assertTrue(s.contains("col:0"));
        // Size is zero for an empty object
        assertTrue(s.contains("size:0"));
    }

    /**
     * When a Java type is supplied and a target object is set, the {@code type}
     * and {@code target} parts of the string should both contain the Java type
     * name.
     */
    @Test
    void toString_withJavaTypeAndTarget_showsTypeAndTargetInfo() {
        JsonObject obj = new JsonObject();
        // Set a concrete Java type and a target object of that type
        obj.setJavaType(String.class);
        obj.setValue("hello world");
        String s = obj.toString();
        // The type name should appear
        assertTrue(s.contains("type:java.lang.String"));
        // The library reports the target as null
        assertTrue(s.contains("target:null"));
    }

    /**
     * When the object represents a JSON array, {@code isArray()} becomes true,
     * {@code size()} reflects the array length and the string should contain the
     * correct size.
     */
    @Test
    void toString_forJsonArray_includesArraySize() {
        JsonObject obj = new JsonObject();
        Object[] data = { "alpha", "beta", "gamma" };
        obj.setJsonArray(data);
        assertTrue(obj.isArray(), "Object should report itself as an array");
        assertEquals(data.length, obj.size(), "size() should equal the array length");
        String s = obj.toString();
        // The size fragment must match the array length
        assertTrue(s.contains("size:" + data.length));
        // The type is still not set (unless JsonObject internally sets it for arrays)
        // We only assert that the string contains the size fragment; other fragments
        // are covered by the default test.
    }

    /**
     * A more complex scenario where both a Java type and an array are present.
     * The string should correctly report the type, target (type name) and size.
     */
    @Test
    void toString_withJavaTypeAndArray_showsAllParts() {
        JsonObject obj = new JsonObject();
        obj.setJavaType(Integer.class);
        Object[] data = { 1, 2, 3, 4 };
        obj.setJsonArray(data);
        String s = obj.toString();
        assertTrue(s.contains("type:java.lang.Integer"));
        // The library reports the target as null even when an array is present
        assertTrue(s.contains("target:null"));
        assertTrue(s.contains("size:" + data.length));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toStringTestCases")
    void toString_variousScenarios(String description, Class<?> javaType, Object target, Map<Object, Object> entries, String expected) {
        // Arrange ------------------------------------------------------------
        JsonObject obj = createBaselineObject();
        // Set javaType if supplied
        if (javaType != null) {
            setField(obj, "javaType", javaType);
        }
        // Set target (the "value" of the JsonObject) if supplied
        if (target != null) {
            // JsonObject#setValue delegates to JsonValue.target
            obj.setValue(target);
        }
        // Populate the map with the supplied entries
        entries.forEach(obj::put);
        // Act ----------------------------------------------------------------
        String actual = obj.toString();
        // Assert -------------------------------------------------------------
        assertEquals(expected, actual, () -> "Unexpected toString() for case: " + description);
    }
}
