package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonWriter_ensureJsonPrimitiveKeys_Test {

    /**
     * Shared map instances used by the tests.
     */
    private static Map<String, Object> stringKeyMap;

    private static Map<Object, Object> mixedKeyMap;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise maps that will be reused across test methods.
        stringKeyMap = new HashMap<>();
        stringKeyMap.put("first", 1);
        stringKeyMap.put("second", "value");
        mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("onlyStringKey", "value");
        // Integer key breaks the rule
        mixedKeyMap.put(123, "nonStringKey");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references (good practice, not strictly needed).
        stringKeyMap = null;
        mixedKeyMap = null;
    }

    /**
     * Provides maps together with the expected boolean result.
     *
     * <p>All entries correspond to the “true”/“false” expectations from the
     * supplied JSON test cases.
     */
    private static Stream<Arguments> booleanResultProvider() {
        return Stream.of(// All keys are Strings
        Arguments.of(Map.of("a", 1, "b", 2, "c", "value"), true), Arguments.of(new HashMap<String, Integer>() {

            {
                put("key", 42);
            }
        }, true), // Map contains a non‑String key
        Arguments.of(Map.of(1, "one", "two", 2), false), Arguments.of(new LinkedHashMap<Object, String>() {

            {
                put("first", "ok");
                put(3.14, "pi");
                put("last", "ok");
            }
        }, false), // Empty map
        Arguments.of(Collections.emptyMap(), true), // Map with null key
        Arguments.of(new HashMap<Object, String>() {

            {
                put(null, "nullKey");
                put("valid", "value");
            }
        }, false), // Unmodifiable map with all String keys
        Arguments.of(Collections.unmodifiableMap(Map.of("x", 10, "y", 20)), true), Arguments.of(Collections.unmodifiableMap(new HashMap<String, String>() {

            {
                put("alpha", "a");
                put("beta", "b");
            }
        }), true), // ConcurrentHashMap with all String keys
        Arguments.of(new ConcurrentHashMap<String, Integer>() {

            {
                put("c1", 1);
                put("c2", 2);
                put("c3", 3);
            }
        }, true), // TreeMap with all String keys
        Arguments.of(new TreeMap<String, String>() {

            {
                put("apple", "red");
                put("banana", "yellow");
                put("cherry", "dark red");
            }
        }, true), // Map with CharSequence (non‑String) key
        Arguments.of(Map.of(new StringBuilder("sbKey"), "value", "normal", 5), false), Arguments.of(new HashMap<Object, Integer>() {

            {
                put(new StringBuffer("buf"), 42);
                put("ok", 1);
            }
        }, false), // Custom Map whose keySet is empty but map holds entries
        Arguments.of(new AbstractMap<String, Integer>() {

            private final Map<String, Integer> backing = Map.of("hidden", 99);

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return backing.entrySet();
            }

            @Override
            public Set<String> keySet() {
                // deliberately empty
                return Collections.emptySet();
            }
        }, true));
    }

    /**
     * Provides maps together with the expected exception class.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>Passing {@code null} as the map argument.</li>
     *   <li>A custom {@code Map} implementation whose {@code keySet()} returns {@code null}.</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null map argument
        Arguments.of(null, NullPointerException.class), // Map with null keySet
        Arguments.of(new AbstractMap<Object, Integer>() {

            @Override
            public Set<Entry<Object, Integer>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public Set<Object> keySet() {
                // triggers NPE in the for‑each loop
                return null;
            }

            @Override
            public Collection<Integer> values() {
                return Collections.emptyList();
            }

            @Override
            public Integer get(Object key) {
                return null;
            }

            @Override
            public Integer put(Object key, Integer value) {
                return null;
            }
        }, NullPointerException.class));
    }

    @Test
    void ensureJsonPrimitiveKeys_AllStringKeys_ReturnsTrue() {
        // GIVEN a map whose keys are all instances of String
        Map<String, Object> map = new HashMap<>(stringKeyMap);
        // WHEN the static method is invoked
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN it should return true
        assertTrue(result, "Expected true when all keys are Strings");
    }

    @Test
    void ensureJsonPrimitiveKeys_NonStringKey_ReturnsFalse() {
        // GIVEN a map that contains at least one non‑String key
        Map<Object, Object> map = new HashMap<>(mixedKeyMap);
        // WHEN the static method is invoked
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN it should return false
        assertFalse(result, "Expected false when a non‑String key is present");
    }

    @Test
    void ensureJsonPrimitiveKeys_EmptyMap_ReturnsTrue() {
        // GIVEN an empty map (no keys to violate the rule)
        Map<Object, Object> emptyMap = new HashMap<>();
        // WHEN the static method is invoked
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(emptyMap);
        // THEN it should return true (vacuously true)
        assertTrue(result, "Expected true for an empty map");
    }

    @Test
    void ensureJsonPrimitiveKeys_NullKey_ReturnsFalse() {
        // GIVEN a map that contains a null key (null is not an instance of String)
        Map<Object, Object> map = new HashMap<>();
        map.put(null, "value");
        // WHEN the static method is invoked
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN it should return false because null does not satisfy instanceof String
        assertFalse(result, "Expected false when a null key is present");
    }

    @ParameterizedTest(name = "ensureJsonPrimitiveKeys Boolean Result – {index}")
    @MethodSource("booleanResultProvider")
    void ensureJsonPrimitiveKeys_ReturnsExpectedResult(Map<?, ?> map, boolean expected) {
        // WHEN the static method is invoked
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN the result matches the expectation from the test case
        assertEquals(expected, result, () -> "Expected " + expected + " for map: " + map);
    }

    @ParameterizedTest(name = "ensureJsonPrimitiveKeys Exception – {index}")
    @MethodSource("exceptionProvider")
    void ensureJsonPrimitiveKeys_ThrowsExpectedException(Map<?, ?> map, Class<? extends Throwable> exceptionClass) {
        // THEN the method throws the expected exception type
        assertThrows(exceptionClass, () -> JsonWriter.ensureJsonPrimitiveKeys(map), () -> "Expected exception " + exceptionClass.getSimpleName() + " for map: " + map);
    }
}
