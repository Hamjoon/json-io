package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getValueWithDefaultForNull_Test {

    /**
     * Shared map used by several tests – created in {@link #setupBeforeEach()}.
     */
    private Map<String, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mutable map for each test to guarantee isolation.
        map = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map reference – not strictly required but keeps the intent clear.
        map = null;
    }

    private static Stream<Arguments> nonNullValueProvider() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 10);
        map1.put("b", 20);
        Map<Object, String> map2 = new HashMap<>();
        map2.put(null, "zero");
        map2.put("x", null);
        Map<String, String> map3 = new HashMap<>();
        map3.put("k", "value");
        return Stream.of(Arguments.of("Map contains the requested key with a non‑null Integer value; the method should return the map value, ignoring the default.", map1, "a", 99, 10), Arguments.of("Key is null; the map stores a non‑null value for a null key. The method must retrieve that value, not the default.", map2, null, "default", "zero"), Arguments.of("Default value is null but the map supplies a non‑null entry; the method should return the map entry.", map3, "k", null, "value"));
    }

    private static Stream<Arguments> missingKeyProvider() {
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        return Stream.of(Arguments.of("The map does not contain the requested key; the method should return the supplied default value.", map, "z", 99, 99));
    }

    private static Stream<Arguments> nullKeyDisallowedProvider() {
        // Hashtable that already contains a valid entry
        Hashtable<String, String> hashtable = new Hashtable<>() {

            {
                put("valid", "value");
            }
        };
        // TreeMap with natural ordering
        TreeMap<String, String> treeMap = new TreeMap<>() {

            {
                put("a", "value");
            }
        };
        return Stream.of(Arguments.of("Hashtable does not permit null keys; passing a null key should cause NullPointerException.", hashtable), Arguments.of("TreeMap (with natural ordering) rejects null keys and throws NullPointerException on get(null).", treeMap));
    }

    @Test
    void returnsExistingNonNullValue() {
        // given
        String key = "present";
        String expected = "value";
        map.put(key, expected);
        // when
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, "default");
        // then
        assertEquals(expected, actual, "The method should return the value stored in the map when it is non‑null.");
    }

    @Test
    void returnsDefaultWhenKeyIsMissing() {
        // given
        String missingKey = "absent";
        String defaultValue = "default";
        // when
        String actual = MetaUtils.getValueWithDefaultForNull(map, missingKey, defaultValue);
        // then
        assertEquals(defaultValue, actual, "When the key is not present, the supplied default value must be returned.");
    }

    @Test
    void returnsDefaultWhenValueIsNull() {
        // given
        String key = "nullValue";
        map.put(key, null);
        String defaultValue = "default";
        // when
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        // then
        assertEquals(defaultValue, actual, "If the map contains the key but the associated value is null, the default must be returned.");
    }

//     @Test
//     void worksWithDifferentKeyAndValueTypes() {
//         // given
//         Integer intKey = 42;
//         Double doubleValue = 3.14;
//         map.put(intKey, doubleValue);
//         Double defaultValue = -1.0;
//         // when
//         Double actual = MetaUtils.getValueWithDefaultForNull(map, intKey, defaultValue);
//         // then
//         assertEquals(doubleValue, actual, "The method should preserve the generic types and return the stored value.");
//     }

    @Test
    void defaultValueCanBeNullWhenMapReturnsNonNull() {
        // given
        String key = "key";
        String stored = "stored";
        map.put(key, stored);
        // default value deliberately set to null
        String defaultValue = null;
        // when
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        // then
        assertEquals(stored, actual, "When the map contains a non‑null value, that value takes precedence over a null default.");
    }

    @Test
    void returnsNullWhenMapContainsKeyAndDefaultIsNull() {
        // given
        String key = "key";
        map.put(key, null);
        String defaultValue = null;
        // when
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        // then
        assertNull(actual, "If both the map value and the default are null, the method should return null.");
    }

    /**
     * Group: Non‑null value returned from map.
     *
     * Covers three sub‑cases:
     * <ul>
     *   <li>Integer value present.</li>
     *   <li>Null key with a non‑null value stored under a {@code null} key.</li>
     *   <li>Default value is {@code null} but map supplies a non‑null entry.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonNullValueProvider")
    void nonNullValueReturnedFromMap(String description, Map<?, ?> inputMap, Object key, Object defaultValue, Object expected) {
        // when
        Object actual = MetaUtils.getValueWithDefaultForNull(inputMap, key, defaultValue);
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Group: Missing key returns default.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("missingKeyProvider")
    void missingKeyReturnsDefault(String description, Map<String, Integer> inputMap, String key, Integer defaultValue, Integer expected) {
        Integer actual = MetaUtils.getValueWithDefaultForNull(inputMap, key, defaultValue);
        assertEquals(expected, actual, description);
    }

    /**
     * Group: Map returns null value uses default.
     */
    @Test
    void mapReturnsNullValueUsesDefault() {
        Map<String, String> m = new HashMap<>();
        m.put("a", null);
        String actual = MetaUtils.getValueWithDefaultForNull(m, "a", "fallback");
        assertEquals("fallback", actual, "Key exists but its associated value is null; the method must return the default instead of null.");
    }

    /**
     * Group: Map is null throws NullPointerException.
     */
    @Test
    void mapIsNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(null, "any", 0), "Passing a null map should result in a NullPointerException because the method dereferences the map.");
    }

    /**
     * Group: Key type mismatch returns default.
     */
    @Test
    void keyTypeMismatchReturnsDefault() {
        Map<Integer, String> intKeyMap = new HashMap<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        String actual = MetaUtils.getValueWithDefaultForNull(intKeyMap, "1", "default");
        assertEquals("default", actual, "The map's keys are integers but the supplied key is a string; map.get returns null, so the method should return the default.");
    }

    /**
     * Group: Default null when map value null returns null.
     */
    @Test
    void defaultNullWhenMapValueNullReturnsNull() {
        Map<String, String> m = new HashMap<>();
        m.put("k", null);
        String actual = MetaUtils.getValueWithDefaultForNull(m, "k", null);
        assertNull(actual, "Both the map value and the default are null; the method should return null.");
    }

    /**
     * Group: Type mismatch causes ClassCastException.
     */
    @Test
    void typeMismatchCausesClassCastException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("num", 123);
        // The generic type V is inferred from the default value (String), so a cast to String is attempted.
        assertThrows(ClassCastException.class, () -> MetaUtils.getValueWithDefaultForNull(map, "num", "default"), "The map stores an Integer but the generic type V is inferred from a String default; the cast should fail.");
    }

    /**
     * Group: Null key on map that disallows null keys.
     *
     * Two sub‑cases: {@link Hashtable} and {@link TreeMap}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullKeyDisallowedProvider")
    void nullKeyOnMapDisallowingNullKeys(String description, Map<String, String> map) {
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(map, null, "default"), description);
    }

    /**
     * Group: Map get throws runtime exception.
     *
     * A custom {@link AbstractMap} implementation that throws {@link IllegalStateException}
     * from its {@code get} method.
     */
    @Test
    void mapGetThrowsRuntimeException() {
        Map<String, String> explodingMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String get(Object key) {
                throw new IllegalStateException("forced failure");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MetaUtils.getValueWithDefaultForNull(explodingMap, "any", "fallback"), "A custom Map implementation that deliberately throws an IllegalStateException from get(Object) should propagate that exception through the utility method.");
        assertEquals("forced failure", ex.getMessage());
    }
}