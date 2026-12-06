package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// allows @BeforeAll / @AfterAll non‑static
@TestInstance(Lifecycle.PER_CLASS)
class MetaUtils_getValueWithDefaultForNull_Test {

    /**
     * Map used in the individual test cases.
     */
    private Map<Object, Object> map;

    /**
     * Minimal Map implementation that throws {@link IllegalStateException}
     * from {@link #get(Object)}. All other methods are either unsupported
     * or return simple defaults – they are not used by the test.
     */
    private static class ExceptionMap<K, V> extends AbstractMap<K, V> {

        @Override
        public V get(Object key) {
            throw new IllegalStateException("ExceptionMap.get invoked");
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mutable map for each test to guarantee isolation.
        map = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map reference to help GC and avoid accidental reuse.
        map.clear();
        map = null;
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     *
     * The tuple order is:
     *   1. map (may be null)
     *   2. key (may be null)
     *   3. defaultValue (may be null)
     *   4. expected result OR expected exception class
     *   5. description (used as the test display name)
     */
    static Stream<Arguments> provideCases() {
        List<Arguments> args = new ArrayList<>();
        // 1. Key exists and maps to a non‑null value.
        args.add(Arguments.of(new HashMap<>(Map.of("apple", "red", "banana", "yellow")), "apple", "green", "red", "Key exists and maps to a non‑null value; method should return the stored value, ignoring the default."));
        // 2. Key exists but its value is null.
        args.add(Arguments.of(new HashMap<>(Map.of("apple", null, "banana", "yellow")), "apple", "green", "green", "Key exists but its value is null; method should fall back to the supplied default."));
        // 3. Key is missing from the map.
        args.add(Arguments.of(new HashMap<>(Map.of("banana", "yellow")), "apple", "green", "green", "Key is missing from the map; map.get returns null, so the default value must be returned."));
        // 4. Empty map – default is an Integer.
        args.add(Arguments.of(new HashMap<>(), "anyKey", 42, 42, "Empty map – any lookup yields null, therefore the default (an Integer) is returned."));
        // 5. Both stored value and default are null.
        Map<Object, Object> map5 = new HashMap<>();
        // actual null key with null value
        map5.put(null, null);
        args.add(Arguments.of(map5, // lookup with a non‑null key
        "nullKey", null, null, "Both the stored value and the default are null; method should return null without throwing."));
        // 6. Lookup with a null key that is not present.
        args.add(Arguments.of(new HashMap<>(Map.of("nullKey", "value")), null, "fallback", "fallback", "Lookup with a null key that is not present in the map; map.get(null) returns null, so the default is returned."));
        // 7. Lookup with a null key and a null default.
        args.add(Arguments.of(new HashMap<>(Map.of("nullKey", "value")), null, null, null, "Lookup with a null key and a null default; result should be null."));
        // 8. Null map triggers NullPointerException.
        args.add(Arguments.of(null, "any", "fallback", NullPointerException.class, "Passing a null map triggers a NullPointerException when map.get is invoked."));
        // 9. Map contains an actual null key mapping to a non‑null value.
        Map<Object, Object> map9 = new HashMap<>();
        map9.put(null, "nullValue");
        args.add(Arguments.of(map9, null, "fallback", "nullValue", "Map contains an actual null key (represented here as the entry with key \"nullKey\") mapping to a non‑null value. Looking up a null key should return the stored value, not the supplied default."));
        // 10. Boolean false stored value.
        args.add(Arguments.of(new HashMap<>(Map.of("boolKey", false)), "boolKey", true, false, "Key exists and maps to Boolean.FALSE. Even though the default is Boolean.TRUE, the method must return the stored false value."));
        // 11. Type mismatch between stored Integer and String default.
        args.add(Arguments.of(new HashMap<>(Map.of("intKey", 5)), "intKey", "five", 5, "Stored value is an Integer while the default is a String. The method should return the Integer from the map."));
        // 12. Default is a mutable List – verify reference equality.
        List<Integer> defaultList = Arrays.asList(1, 2, 3);
        args.add(Arguments.of(new HashMap<>(), "anyKey", defaultList, defaultList, "Empty map with a mutable List as the default. Since the lookup yields null, the exact default List instance should be returned (reference equality)."));
        // 13. Unmodifiable map.
        Map<String, String> unmodMap = Collections.unmodifiableMap(new HashMap<>(Map.of("key", "value")));
        args.add(Arguments.of(unmodMap, "key", "fallback", "value", "Map is an unmodifiable view. The method must still retrieve the stored value without throwing an exception."));
        // 14. TreeMap does not permit null keys – expect NPE.
        Map<String, String> treeMap14 = new TreeMap<>(Map.of("apple", "red", "banana", "yellow"));
        args.add(Arguments.of(treeMap14, null, "fallback", NullPointerException.class, "TreeMap does not permit null keys; invoking map.get(null) throws NullPointerException, which should propagate."));
        // 15. TreeMap with Integer keys – passing String key causes ClassCastException.
        Map<Integer, String> treeMap15 = new TreeMap<>();
        treeMap15.put(1, "one");
        treeMap15.put(2, "two");
        args.add(Arguments.of(treeMap15, // wrong type
        "one", "fallback", ClassCastException.class, "TreeMap is typed with Integer keys; passing a String key causes map.get to throw ClassCastException."));
        // 16. Custom map that throws IllegalStateException on get.
        Map<Object, Object> exceptionMap = new ExceptionMap<>();
        args.add(Arguments.of(exceptionMap, "anyKey", "fallback", IllegalStateException.class, "A custom Map implementation that throws IllegalStateException on get; the method should let this exception propagate."));
        return args.stream();
    }

    @Test
    void returnsExistingNonNullValue() {
        // GIVEN
        String key = "existingKey";
        String expected = "realValue";
        map.put(key, expected);
        String defaultValue = "default";
        // WHEN
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        // THEN
        assertEquals(expected, actual, "Method should return the value present in the map when it is non‑null.");
    }

    @Test
    void returnsDefaultWhenValueIsNull() {
        // GIVEN
        String key = "nullKey";
        map.put(key, null);
        String defaultValue = "default";
        // WHEN
        String actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        // THEN
        assertEquals(defaultValue, actual, "Method should return the default when the map contains a null value.");
    }

    @Test
    void returnsDefaultWhenKeyIsMissing() {
        // GIVEN
        String missingKey = "missingKey";
        String defaultValue = "default";
        // WHEN
        String actual = MetaUtils.getValueWithDefaultForNull(map, missingKey, defaultValue);
        // THEN
        assertEquals(defaultValue, actual, "Method should return the default when the key is not present in the map.");
    }

    @Test
    void worksWithDifferentGenericTypes() {
        // GIVEN
        Integer intKey = 42;
        Integer intValue = 100;
        map.put(intKey, intValue);
        Integer defaultInt = -1;
        // WHEN
        Integer result = MetaUtils.getValueWithDefaultForNull(map, intKey, defaultInt);
        // THEN
        assertEquals(intValue, result, "Method should correctly handle Integer keys and values.");
        // Also verify that a missing key returns the supplied default.
        Integer missingResult = MetaUtils.getValueWithDefaultForNull(map, 999, defaultInt);
        assertEquals(defaultInt, missingResult, "Method should return the default for a missing Integer key.");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("provideCases")
    void testGetValueWithDefaultForNull(Map<?, ?> map, Object key, Object defaultValue, Object expectedOrException, String description) {
        // If the expected outcome is an exception class, verify that it propagates.
        if (expectedOrException instanceof Class) {
            Class<? extends Throwable> expectedException = (Class<? extends Throwable>) expectedOrException;
            assertThrows(expectedException, () -> MetaUtils.getValueWithDefaultForNull(map, key, defaultValue), description);
        } else {
            // Normal return value – invoke the method and compare.
            Object actual = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
            // For mutable collections we want reference equality (as per the JSON spec).
            if (expectedOrException instanceof List) {
                assertSame(expectedOrException, actual, description);
            } else {
                assertEquals(expectedOrException, actual, description);
            }
        }
    }
}