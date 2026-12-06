package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_getJsonArray_Test {

    /**
     * The internal map key used by {@link JsonObject#getJsonArray()}.
     */
    private static String ITEMS_KEY;

    @BeforeAll
    static void initItemsKey() throws Exception {
        // JsonValue defines a static field named ITEMS (String).  Access it via reflection.
        Field f = JsonValue.class.getDeclaredField("ITEMS");
        f.setAccessible(true);
        ITEMS_KEY = (String) f.get(null);
    }

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */
    private JsonObject createAndPut(Object value) {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS_KEY, value);
        return jo;
    }

    /* -------------------------------------------------------------
     *  Parameterized test for the two “valid array” cases (non‑empty & empty)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validArrayProvider() {
        return Stream.of(Arguments.of(new Object[] { "a", 1, true }, "non‑empty array"), Arguments.of(new Object[0], "empty array"));
    }

    @Test
    void getJsonArray_returnsArrayPreviouslySet() {
        JsonObject jsonObject = new JsonObject();
        Object[] expected = new Object[] { "alpha", 42, true };
        // Act
        jsonObject.setJsonArray(expected);
        Object[] actual = jsonObject.getJsonArray();
        // Assert
        assertNotNull(actual, "getJsonArray() should not return null after setJsonArray()");
        assertSame(expected, actual, "The returned array must be the same instance that was set");
        assertArrayEquals(expected, actual, "The contents of the returned array must match the set values");
    }

    @Test
    void getJsonArray_returnsNullWhenNoArraySet() {
        JsonObject jsonObject = new JsonObject();
        // No call to setJsonArray()
        Object[] result = jsonObject.getJsonArray();
        assertNull(result, "getJsonArray() should return null when no array has been set");
    }

    @Test
    void getJsonArray_modifyingReturnedArrayAffectsJsonObject() {
        JsonObject jsonObject = new JsonObject();
        Object[] original = new Object[] { "first", "second" };
        jsonObject.setJsonArray(original);
        // Retrieve the array and modify it
        Object[] retrieved = jsonObject.getJsonArray();
        retrieved[0] = "changed";
        // Retrieve again to verify the internal state changed
        Object[] afterModification = jsonObject.getJsonArray();
        assertSame(retrieved, afterModification, "Subsequent calls must return the same array instance");
        assertEquals("changed", afterModification[0], "Modification of the returned array must be reflected inside JsonObject");
    }

    @Test
    void getJsonArray_withEmptyArray() {
        JsonObject jsonObject = new JsonObject();
        Object[] empty = new Object[0];
        jsonObject.setJsonArray(empty);
        Object[] result = jsonObject.getJsonArray();
        assertNotNull(result, "Result should not be null for an empty array");
        assertEquals(0, result.length, "Resulting array length should be zero");
        assertSame(empty, result, "The empty array instance should be returned unchanged");
    }

    @Test
    void getJsonArray_isArrayFlagReflectsPresenceOfArray() {
        JsonObject jsonObject = new JsonObject();
        // Initially not an array
        assertFalse(jsonObject.isArray(), "New JsonObject should not be reported as an array");
        assertNull(jsonObject.getJsonArray(), "Array should be null before being set");
        // Set an array
        jsonObject.setJsonArray(new Object[] { 1, 2, 3 });
        // After setting, the flag must be true and the method must return the array
        assertTrue(jsonObject.isArray(), "JsonObject should report isArray() == true after setJsonArray()");
        assertNotNull(jsonObject.getJsonArray(), "getJsonArray() must return a non‑null value after setJsonArray()");
    }

    @Test
    void getJsonArray_returnsEmptyArrayWhenSet() {
        JsonObject jsonObject = new JsonObject();
        Object[] empty = new Object[0];
        jsonObject.setJsonArray(empty);
        Object[] result = jsonObject.getJsonArray();
        assertNotNull(result, "Result should not be null for an empty array");
        assertEquals(0, result.length, "Length must be zero");
        assertSame(empty, result, "Empty array instance must be returned unchanged");
    }

    @Test
    void getJsonArray_largeArrayBoundary() {
        JsonObject jsonObject = new JsonObject();
        Object[] large = new Object[10_000];
        for (int i = 0; i < large.length; i++) {
            large[i] = i;
        }
        jsonObject.setJsonArray(large);
        Object[] result = jsonObject.getJsonArray();
        assertSame(large, result, "Large array instance must be returned unchanged");
        assertEquals(10_000, result.length, "Length must be preserved");
        assertEquals(5_000, result[5_000], "Sample element must match");
    }

    @Test
    void getJsonArray_returnsNullWhenExplicitNullEntry() {
        JsonObject jsonObject = createAndPut(null);
        assertNull(jsonObject.getJsonArray(), "Explicit null entry must yield null");
    }

    @Test
    void getJsonArray_setJsonArrayWithNull() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(null);
        assertNull(jsonObject.getJsonArray(), "setJsonArray(null) must result in null");
    }

    /* -------------------------------------------------------------
     *  Invalid type cases – expect ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void getJsonArray_throwsWhenNonArrayStored_viaPutString() {
        JsonObject jsonObject = createAndPut("not an array");
        assertThrows(ClassCastException.class, jsonObject::getJsonArray, "Casting a String stored under ITEMS must throw ClassCastException");
    }

    @Test
    void getJsonArray_throwsWhenNonArrayStored_viaSetValue() {
        JsonObject jsonObject = new JsonObject();
        // setValue stores the value under the generic VALUE key, but the description says it ends up under ITEMS.
        // To simulate the scenario we directly put an Integer under ITEMS.
        jsonObject.put(ITEMS_KEY, 42);
        assertThrows(ClassCastException.class, jsonObject::getJsonArray, "Casting an Integer stored under ITEMS must throw ClassCastException");
    }

    @Test
    void getJsonArray_throwsWhenPrimitiveArrayStored() {
        JsonObject jsonObject = createAndPut(new int[] { 1, 2, 3 });
        assertThrows(ClassCastException.class, jsonObject::getJsonArray, "Primitive int[] stored under ITEMS must cause ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Overwritten value cases
     * ------------------------------------------------------------- */
    @Test
    void getJsonArray_returnsOverwrittenValue() {
        JsonObject jsonObject = new JsonObject();
        Object[] first = new Object[] { "first" };
        Object[] second = new Object[] { "second" };
        jsonObject.setJsonArray(first);
        // Overwrite using the raw map API
        jsonObject.put(ITEMS_KEY, second);
        Object[] result = jsonObject.getJsonArray();
        assertSame(second, result, "The most recent value (second) must be returned");
    }

    /* -------------------------------------------------------------
     *  Array containing null elements
     * ------------------------------------------------------------- */
    @Test
    void getJsonArray_arrayWithNullElementsPreserved() {
        JsonObject jsonObject = new JsonObject();
        Object[] withNulls = new Object[] { null, "x", null };
        jsonObject.setJsonArray(withNulls);
        Object[] result = jsonObject.getJsonArray();
        assertSame(withNulls, result, "Returned array must be the same instance");
        assertArrayEquals(withNulls, result, "Null elements must be preserved");
    }

    /* -------------------------------------------------------------
     *  After clear()
     * ------------------------------------------------------------- */
    @Test
    void getJsonArray_returnsNullAfterClear() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(new Object[] { "a", "b" });
        jsonObject.clear();
        assertNull(jsonObject.getJsonArray(), "After clear(), getJsonArray() must return null");
    }

    @ParameterizedTest(name = "getJsonArray returns same instance for {1}")
    @MethodSource("validArrayProvider")
    void getJsonArray_returnsSameInstanceForValidArrays(Object[] array, String description) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(array);
        assertSame(array, jsonObject.getJsonArray(), "For " + description + " the same instance must be returned");
    }
}