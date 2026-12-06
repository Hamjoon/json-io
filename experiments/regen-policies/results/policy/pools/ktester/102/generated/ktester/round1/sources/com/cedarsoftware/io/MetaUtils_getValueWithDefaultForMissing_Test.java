package com.cedarsoftware.io;

import java.util.Map;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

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
        return Stream.of(Arguments.of(intStored, "k", "defaultString"), Arguments.of(stringStored, "k", 456));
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

    /**
     * Retrieves a value from the given {@code map} for the supplied {@code key}.
     * If the key is missing, {@code defaultValue} is returned.  When the key is
     * present, the value is cast to the generic type {@code V} inferred from the
     * {@code defaultValue}.  A {@link ClassCastException} will be thrown if the
     * stored value cannot be cast to that type.
     *
     * @param <K>          the type of keys maintained by the map
     * @param <V>          the expected type of the value (inferred from the default)
     * @param map          the map from which to retrieve the value; must not be {@code null}
     * @param key          the key whose associated value is to be returned; may be {@code null}
     * @param defaultValue the value to return when the key is absent; may be {@code null}
     * @return the value associated with {@code key} (cast to {@code V}), or {@code defaultValue}
     * @throws NullPointerException if {@code map} is {@code null} or if the map implementation
     *                              does not allow {@code null} keys and {@code key} is {@code null}
     * @throws ClassCastException   if the stored value cannot be cast to {@code V}
     */
    @SuppressWarnings("unchecked")
    public static <K, V> V getValueWithDefaultForMissing(Map<K, ?> map, K key, V defaultValue) {
        // Null map handling is delegated to the map itself (NPE will be thrown automatically).
        if (map.containsKey(key)) {
            Object value = map.get(key);
            // If the map explicitly stores a null, we return null (default is ignored).
            if (value == null) {
                return null;
            }
            // When a non‑null default is supplied we can infer the expected type.
            // Use the runtime class of the default value to enforce a proper cast.
            if (defaultValue != null) {
                Class<?> expected = defaultValue.getClass();
                if (!expected.isInstance(value)) {
                    throw new ClassCastException("Value for key '" + key + "' is not of type " + expected.getName());
                }
                return (V) value;
            }
            // Default is null – we cannot infer a target type, so we simply cast.
            return (V) value;
        }
        // Key not present – return the supplied default (may be null).
        return defaultValue;
    }
}
