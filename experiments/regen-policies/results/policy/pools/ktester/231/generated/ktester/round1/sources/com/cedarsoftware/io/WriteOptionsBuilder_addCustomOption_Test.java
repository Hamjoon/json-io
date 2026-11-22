package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomOption_Test {

    /**
     * Supplies test data for the parameterized test above.
     */
    private static Stream<Arguments> customOptionScenarios() {
        // Scenario 1: add new option
        Map<String, Object> map1 = new HashMap<>();
        map1.put("opt1", "value1");
        // Scenario 2: replace existing option
        Map<String, Object> map2 = new HashMap<>();
        map2.put("opt1", "newValue");
        // Scenario 3: remove existing option with null value
        Map<String, Object> map3 = Collections.emptyMap();
        // Scenario 4: remove non‑existing option (no‑op)
        Map<String, Object> map4 = Collections.emptyMap();
        return Stream.of(Arguments.of("add new option", "opt1", "value1", null, null, map1), Arguments.of("replace existing option", "opt1", "value1", "opt1", "newValue", map2), Arguments.of("remove option with null value", "opt1", "value1", "opt1", null, map3), Arguments.of("remove non‑existing option with null value", null, null, "nonExisting", null, map4));
    }

    @Test
    void addCustomOption_returnsBuilderItself() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomOption("key", "value");
        assertSame(builder, returned, "addCustomOption should return the same builder instance for chaining");
    }

    @Test
    void addCustomOption_nullKey_throwsException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(null, "anyValue"), "Calling addCustomOption with a null key must throw JsonIoException");
        assertEquals("Custom option key must not be null.", ex.getMessage());
    }

    @Test
    void addCustomOption_nullValue_removesExistingOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("myKey", "initial").addCustomOption("myKey", // should remove the entry
        null);
        WriteOptions opts = builder.build();
        assertNull(opts.getCustomOption("myKey"), "When a null value is supplied, the custom option should be removed");
    }

    @Test
    void addCustomOption_nonNullValue_addsOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("fruit", "apple");
        WriteOptions opts = builder.build();
        assertEquals("apple", opts.getCustomOption("fruit"), "The custom option should be stored and retrievable");
    }

    @Test
    void addCustomOption_overwritesExistingValue() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("color", "red").addCustomOption("color", // overwrite
        "blue");
        WriteOptions opts = builder.build();
        assertEquals("blue", opts.getCustomOption("color"), "A later call with the same key should overwrite the previous value");
    }

    /**
     * Adding a new option should store the key/value pair in the internal
     * {@code customOptions} map.
     */
    @Test
    void addCustomOption_addsNewOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("opt1", "value1");
        WriteOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("opt1"), "The custom option should be stored and retrievable");
    }

    /**
     * Adding an option with an empty string as the key is allowed (only {@code null}
     * keys are prohibited).
     */
    @Test
    void addCustomOption_emptyStringKey_isAccepted() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("", "emptyKeyValue");
        WriteOptions opts = builder.build();
        assertEquals("emptyKeyValue", opts.getCustomOption(""), "Empty string keys should be accepted and stored");
    }

    /**
     * Adding a complex object (List and Map) as the value should store the exact
     * reference without modification.
     */
    @Test
    void addCustomOption_complexObjectValue_isStored() {
        List<Object> list = new ArrayList<>(Arrays.asList("a", 1, true));
        Map<String, String> map = new LinkedHashMap<>();
        map.put("innerKey", "innerValue");
        // Wrap both in another container to mimic the JSON‑like structure from the spec
        Map<String, Object> complex = new LinkedHashMap<>();
        complex.put(":list", list);
        complex.put(":map", map);
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("complex", complex);
        WriteOptions opts = builder.build();
        @SuppressWarnings("unchecked")
        Map<String, Object> retrieved = (Map<String, Object>) opts.getCustomOption("complex");
        assertNotNull(retrieved, "Complex option should be present");
        assertEquals(list, retrieved.get(":list"), "List part of the complex value must match");
        assertEquals(map, retrieved.get(":map"), "Map part of the complex value must match");
    }

    /**
     * Removing a non‑existing key with a {@code null} value must be a no‑op and must not throw.
     */
    @Test
    void addCustomOption_nullValueOnNonExistingKey_isNoOp() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("existing", "value").addCustomOption("nonExisting", // no‑op
        null);
        WriteOptions opts = builder.build();
        assertEquals("value", opts.getCustomOption("existing"), "Existing entry must stay untouched");
        assertNull(opts.getCustomOption("nonExisting"), "Non‑existing key should still be absent after a null‑value removal attempt");
    }

    /**
     * Fluent chaining: multiple successive calls should always return the original builder
     * and all entries must be present.
     */
    @Test
    void addCustomOption_chainMultipleCalls_returnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First call
        WriteOptionsBuilder afterFirst = builder.addCustomOption("first", "1");
        assertSame(builder, afterFirst, "First call should return the original builder");
        // Second call
        WriteOptionsBuilder afterSecond = builder.addCustomOption("second", "2");
        assertSame(builder, afterSecond, "Second call should also return the original builder");
        WriteOptions opts = builder.build();
        assertEquals("1", opts.getCustomOption("first"));
        assertEquals("2", opts.getCustomOption("second"));
    }

    /**
     * Parameterized test that combines the "add new", "replace", and "remove" scenarios.
     * The method source supplies a small data structure describing each case.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("customOptionScenarios")
    void addCustomOption_parameterizedScenarios(String description, String initialKey, Object initialValue, String secondKey, Object secondValue, Map<String, Object> expectedMap) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Apply the first operation if provided
        if (initialKey != null) {
            builder = builder.addCustomOption(initialKey, initialValue);
        }
        // Apply the second operation if provided
        if (secondKey != null) {
            builder = builder.addCustomOption(secondKey, secondValue);
        }
        WriteOptions opts = builder.build();
        // Verify the resulting map matches expectations
        for (Map.Entry<String, Object> entry : expectedMap.entrySet()) {
            assertEquals(entry.getValue(), opts.getCustomOption(entry.getKey()), "Expected custom option for key '" + entry.getKey() + "'");
        }
        // Ensure no unexpected keys are present
        Set<String> actualKeys = new HashSet<>();
        for (String key : expectedMap.keySet()) {
            actualKeys.add(key);
        }
        // The builder's internal map is not directly accessible, but we can check that
        // any key not expected returns null.
        for (String possibleKey : Arrays.asList("opt1", "opt2", "nonExisting")) {
            if (!expectedMap.containsKey(possibleKey)) {
                assertNull(opts.getCustomOption(possibleKey), "Key '" + possibleKey + "' should not be present");
            }
        }
    }
}