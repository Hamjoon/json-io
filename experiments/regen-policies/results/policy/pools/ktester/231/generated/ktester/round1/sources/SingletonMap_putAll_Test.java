package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_putAll_Test {

    /**
     * Supplies all argument variations described in the JSON test case list.
     *
     * @return a stream of {@link Arguments} where each entry contains a description
     *         and the map to be passed to {@code putAll}.
     */
    static Stream<Arguments> putAllArguments() {
        // 1. null argument
        Map<?, ?> nullMap = null;
        // 2. empty map (Collections.emptyMap)
        Map<String, String> emptyMap = Collections.emptyMap();
        // 3. map with multiple entries
        Map<String, Integer> manyEntries = Map.of("a", 1, "b", 2);
        // 4. map containing a null key
        Map<String, Integer> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, 42);
        // 5. map containing a null value
        Map<String, Integer> nullValueMap = new HashMap<>();
        nullValueMap.put("key", null);
        // 6. map with exactly one entry
        Map<String, String> singleEntry = Map.of("onlyKey", "onlyValue");
        // 7. unmodifiable map wrapper
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(Map.of("x", 10, "y", 20));
        // 8. mutable HashMap with several entries (double‑brace initialization)
        Map<String, Integer> mutableHashMap = new HashMap<>() {

            {
                put("a", 1);
                put("b", 2);
                put("c", 3);
            }
        };
        // 9. TreeMap with entries
        Map<String, String> treeMap = new TreeMap<>() {

            {
                put("alpha", "A");
                put("beta", "B");
            }
        };
        // 10. self‑reference (the SingletonMap instance itself)
        // Will be created inside the argument supplier to avoid sharing state.
        // The placeholder will be replaced later in the stream builder.
        SingletonMap<String, Object> selfReferencePlaceholder = new SingletonMap<>("selfKey", "selfValue");
        // 11. ConcurrentHashMap with several entries
        Map<String, String> concurrentMap = new ConcurrentHashMap<>() {

            {
                put("k1", "v1");
                put("k2", "v2");
                put("k3", "v3");
            }
        };
        // 12. Custom AbstractMap that returns an empty entry set
        Map<String, Integer> customAbstractMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.emptySet();
            }
        };
        // 13. map containing both a null key and a null value
        Map<String, String> nullKeyAndValueMap = new HashMap<>();
        nullKeyAndValueMap.put(null, null);
        // Build the argument list, inserting the self‑reference where needed.
        return Stream.of(Arguments.of("Calling putAll with a null argument should immediately throw UnsupportedOperationException.", nullMap), Arguments.of("Calling putAll with an empty map should still throw UnsupportedOperationException.", emptyMap), Arguments.of("Calling putAll with a map containing multiple entries should throw UnsupportedOperationException.", manyEntries), Arguments.of("Calling putAll with a map that has a null key should still result in UnsupportedOperationException.", nullKeyMap), Arguments.of("Calling putAll with a map that contains a null value should also throw UnsupportedOperationException.", nullValueMap), Arguments.of("Calling putAll with a map that contains exactly one entry should still throw UnsupportedOperationException.", singleEntry), Arguments.of("Calling putAll with an unmodifiable map must still result in UnsupportedOperationException.", unmodifiable), Arguments.of("Calling putAll with a mutable HashMap containing several entries should still throw UnsupportedOperationException.", mutableHashMap), Arguments.of("Calling putAll with a TreeMap (sorted map) should also throw UnsupportedOperationException.", treeMap), Arguments.of("Calling putAll with the SingletonMap instance itself (self‑reference) must still throw UnsupportedOperationException.", selfReferencePlaceholder), Arguments.of("Calling putAll with a concurrent map containing multiple entries should still throw UnsupportedOperationException.", concurrentMap), Arguments.of("Calling putAll with a custom AbstractMap implementation (empty entry set) must still throw UnsupportedOperationException.", customAbstractMap), Arguments.of("Calling putAll with a map that contains both a null key and a null value should still throw UnsupportedOperationException.", nullKeyAndValueMap));
    }

    @Test
    void putAllOnEmptySingletonMapThrows() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("a", "b");
        other.put("c", "d");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> empty.putAll(other));
        assertEquals("Cannot add items to SingletonMap", ex.getMessage());
    }

    @Test
    void putAllOnPopulatedSingletonMapThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 1);
        Map<String, Integer> other = Map.of("x", 10);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.putAll(other));
        assertEquals("Cannot add items to SingletonMap", ex.getMessage());
    }

    @Test
    void putAllWithEmptyArgumentThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        // immutable empty map
        Map<String, String> emptyMap = Map.of();
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(emptyMap));
    }

    @Test
    void putAllWithNullArgumentThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        // The method itself throws UnsupportedOperationException before it could
        // dereference the argument, so a null argument is also rejected.
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(null));
    }

    /**
     * Executes {@link SingletonMap#putAll(Map)} with a variety of argument
     * maps (including {@code null}) and verifies that an
     * {@link UnsupportedOperationException} with the expected message is
     * always thrown.
     *
     * @param description textual description of the scenario (used for test name)
     * @param argument    the map supplied to {@code putAll}; may be {@code null}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("putAllArguments")
    void putAllThrowsUnsupportedOperationException(String description, Map<?, ?> argument) {
        // The SingletonMap instance under test – its internal state is irrelevant.
        SingletonMap<String, Object> map = new SingletonMap<>("key", "value");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, // cast to raw Map to satisfy generics
        () -> map.putAll((Map) argument));
        assertEquals("Cannot add items to SingletonMap", ex.getMessage(), "Unexpected exception message for scenario: " + description);
    }
}
