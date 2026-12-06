package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Hashtable;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getValueWithDefaultForMissing_Test {

    private static Stream<Arguments> defaultNullProvider() {
        Map<String, Object> empty = new HashMap<>();
        Map<String, Object> withValue = new HashMap<>();
        withValue.put("presentKey", "value");
        return Stream.of(Arguments.of(empty, "missingKey", null, null), Arguments.of(withValue, "presentKey", null, "value"));
    }

    private static Stream<Arguments> missingKeyReturnsDefaultProvider() {
        Map<String, Object> empty = new HashMap<>();
        Map<String, Object> present = new HashMap<>();
        present.put("present", "value");
        return Stream.of(Arguments.of(empty, "missingKey", "defaultVal", "defaultVal"), Arguments.of(present, "absent", 123, 123));
    }

    private static Stream<Arguments> classCastExceptionProvider() {
        Map<String, Object> intStored = new HashMap<>();
        // Integer stored
        intStored.put("k", 123);
        Map<String, Object> stringStored = new HashMap<>();
        // String stored
        stringStored.put("k", "stringValue");
        return Stream.of(// expecting String, got Integer
        Arguments.of(intStored, "k", "defaultString"), // expecting Integer, got String
        Arguments.of(stringStored, "k", 456));
    }

    @Test
    void returnsDefaultWhenKeyIsMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Integer defaultValue = 99;
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "c", defaultValue);
        assertEquals(defaultValue, result, "When the key is absent the default value should be returned");
    }

    @Test
    void returnsStoredValueWhenKeyIsPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "storedValue");
        String defaultValue = "defaultValue";
        String result = MetaUtils.getValueWithDefaultForMissing(map, "key", defaultValue);
        assertEquals("storedValue", result, "When the key is present the stored value should be returned");
    }

    @Test
    void returnsNullWhenKeyIsPresentAndValueIsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("nullKey", null);
        // any non‑null default
        Object defaultValue = new Object();
        Object result = MetaUtils.getValueWithDefaultForMissing(map, "nullKey", defaultValue);
        assertNull(result, "When the map contains the key with a null value, null should be returned (not the default)");
    }

    @Test
    void worksWithDifferentKeyAndValueTypes() {
        Map<Integer, Double> map = new HashMap<>();
        map.put(10, 3.14);
        Double defaultValue = 2.71;
        Double result = MetaUtils.getValueWithDefaultForMissing(map, 10, defaultValue);
        assertEquals(3.14, result, 0.0001, "Should correctly return a Double value for an Integer key");
    }

    @Test
    void defaultIsReturnedWhenMapIsEmpty() {
        Map<String, String> emptyMap = new HashMap<>();
        String defaultValue = "emptyDefault";
        String result = MetaUtils.getValueWithDefaultForMissing(emptyMap, "anyKey", defaultValue);
        assertEquals(defaultValue, result, "When the map is empty the default value should be returned");
    }

    /**
     * Group: "Default value is null"
     * - When the default value is {@code null} and the key is missing, the method should return {@code null}.
     * - When the key is present, the actual map value is returned even if the default is {@code null}.
     */
    @ParameterizedTest(name = "[{index}] map={0}, key={1}, default=null → expected={3}")
    @MethodSource("defaultNullProvider")
    void defaultValueNullScenarios(Map<String, Object> map, String key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue);
        assertEquals(expected, result);
    }

    /**
     * Group: "Missing key returns default"
     * Verifies that a supplied default (String or Integer) is returned when the key is absent.
     */
    @ParameterizedTest(name = "[{index}] map={0}, key={1}, default={2} → expected={3}")
    @MethodSource("missingKeyReturnsDefaultProvider")
    void missingKeyReturnsDefault(Map<String, Object> map, String key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue);
        assertEquals(expected, result);
    }

    /**
     * Group: "Null map handling"
     * The method dereferences the map; a {@link NullPointerException} is expected.
     */
    @Test
    void nullMapThrowsNullPointerException() {
        Map<String, String> nullMap = null;
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForMissing(nullMap, "anyKey", "default"));
    }

    /**
     * Group: "Null key on map that disallows null"
     * {@link Hashtable} does not permit {@code null} keys; invoking {@code containsKey(null)} throws NPE.
     */
    @Test
    void nullKeyOnHashtableThrowsNullPointerException() {
        Hashtable<String, String> hashtable = new Hashtable<>();
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForMissing(hashtable, null, "def"));
    }

    /**
     * Group: "Class cast exception on type mismatch"
     * The generic type {@code V} is inferred from the default value.
     * If the stored map value cannot be cast to that type, a {@link ClassCastException} is thrown.
     */
    @ParameterizedTest(name = "[{index}] map={0}, key={1}, default={2} → throws ClassCastException")
    @MethodSource("classCastExceptionProvider")
    void classCastExceptionOnTypeMismatch(Map<String, Object> map, String key, Object defaultValue) {
        assertThrows(ClassCastException.class, () -> MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue));
    }
}
