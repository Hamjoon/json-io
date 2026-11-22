package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.ParameterizedTest;

class JsonObject_hasValue_Test {

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideHasValueScenarios() {
        JsonObject empty = new JsonObject();
        JsonObject singleValue = new JsonObject();
        singleValue.setValue("v");
        JsonObject singleNonValue = new JsonObject();
        singleNonValue.put("k", "v");
        JsonObject multipleWithValue = new JsonObject();
        multipleWithValue.setValue("v");
        multipleWithValue.put("extra", 1);
        JsonObject multipleWithoutValue = new JsonObject();
        multipleWithoutValue.put("a", 1);
        multipleWithoutValue.put("b", 2);
        return Stream.of(arguments("empty", empty, false), arguments("single non‑VALUE", singleNonValue, false), arguments("single VALUE", singleValue, true), arguments("multiple entries with VALUE", multipleWithValue, false), arguments("multiple entries without VALUE", multipleWithoutValue, false));
    }

    /**
     * Verify that an empty JsonObject reports {@code false} for {@code hasValue()}.
     */
    @Test
    void hasValue_emptyObject_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        assertFalse(jsonObject.hasValue(), "Empty JsonObject should not have a value");
    }

    /**
     * Verify that a JsonObject containing a single entry whose key is the internal
     * {@code VALUE} marker (added via {@code setValue}) reports {@code true}.
     */
    @Test
    void hasValue_setValueSingleEntry_returnsTrue() {
        JsonObject jsonObject = new JsonObject();
        // internally stores under the VALUE key
        jsonObject.setValue("some value");
        assertTrue(jsonObject.hasValue(), "JsonObject with a single VALUE entry should report hasValue() == true");
    }

    /**
     * Verify that a JsonObject with a single non‑VALUE entry reports {@code false}.
     */
    @Test
    void hasValue_singleNonValueEntry_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        // normal map entry, not the VALUE marker
        jsonObject.put("foo", "bar");
        assertFalse(jsonObject.hasValue(), "JsonObject with a single non‑VALUE entry should report hasValue() == false");
    }

    /**
     * Verify that a JsonObject with more than one entry never reports {@code true},
     * even if one of the entries is the VALUE marker.
     */
    @Test
    void hasValue_multipleEntries_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        // adds the VALUE entry
        jsonObject.setValue("first");
        // adds a second entry
        jsonObject.put("extra", 123);
        assertFalse(jsonObject.hasValue(), "JsonObject with more than one entry should report hasValue() == false");
    }

    @Test
    void hasValue_afterClear_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("temp");
        // removes all entries
        jsonObject.clear();
        assertFalse(jsonObject.hasValue(), "After clear() the JsonObject should be empty and hasValue() must be false");
    }

    @Test
    void hasValue_putAllSingleValueEntry_returnsTrue() {
        JsonObject jsonObject = new JsonObject();
        Map<Object, Object> source = new HashMap<>();
        source.put(JsonObject.VALUE, "only");
        jsonObject.putAll(source);
        assertTrue(jsonObject.hasValue(), "putAll() with a single VALUE entry should make hasValue() return true");
    }

    @Test
    void hasValue_putAllValueAndExtra_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        Map<Object, Object> source = new HashMap<>();
        source.put(JsonObject.VALUE, "v");
        source.put("extra", 42);
        jsonObject.putAll(source);
        assertFalse(jsonObject.hasValue(), "putAll() with VALUE plus another entry must return false");
    }

    @Test
    void hasValue_removeNonValueLeavesOnlyValue_returnsTrue() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("v");
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // Remove the non‑VALUE keys
        jsonObject.remove("a");
        jsonObject.remove("b");
        assertTrue(jsonObject.hasValue(), "After removing all non‑VALUE entries only VALUE remains → true");
    }

    @Test
    void hasValue_removeValueEntry_returnsFalse() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("v");
        // Now remove the VALUE entry itself
        jsonObject.remove(JsonObject.VALUE);
        assertFalse(jsonObject.hasValue(), "Removing the VALUE entry should make hasValue() false");
    }

    @Test
    void hasValue_putNullValueEntry_returnsTrue() {
        JsonObject jsonObject = new JsonObject();
        // key is VALUE, value is null
        jsonObject.put(JsonObject.VALUE, null);
        assertTrue(jsonObject.hasValue(), "hasValue() cares only about the key, not the stored value (null is allowed)");
    }

    @Test
    void hasValue_setValue_directCall_returnsTrue() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("any");
        assertTrue(jsonObject.hasValue(), "setValue() always creates a single VALUE entry → true");
    }

    /**
     * Simulates a malformed internal map where {@code size()} reports an incorrect
     * value (e.g., 2) while the map actually contains only the {@code VALUE} entry.
     * This is achieved via reflection by swapping the {@code jsonStore} field with a
     * custom {@link Map} implementation.
     */
    @Test
    void hasValue_artificialSizeMismatch_returnsFalse() throws Exception {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("only");
        // Obtain the original internal map via reflection
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> original = (Map<Object, Object>) storeField.get(jsonObject);
        // Create a delegating map that pretends its size is 2
        Map<Object, Object> fakeMap = new LinkedHashMap<Object, Object>(original) {

            @Override
            public int size() {
                // lie about the size
                return 2;
            }
        };
        // Replace the private final jsonStore field via reflection
        storeField.set(jsonObject, fakeMap);
        assertFalse(jsonObject.hasValue(), "When internal size() reports >1 even though only VALUE is present, hasValue() must be false");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @org.junit.jupiter.params.provider.MethodSource("provideHasValueScenarios")
    void hasValue_parameterizedScenarios(String description, JsonObject jsonObject, boolean expected) {
        assertEquals(expected, jsonObject.hasValue(), "Scenario '" + description + "' expected hasValue() == " + expected);
    }
}
