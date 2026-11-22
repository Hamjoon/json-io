package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.function.Supplier;
import java.util.stream.Stream;

class SingletonMap_putAll_Test {

    private SingletonMap<String, String> singletonMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonMap with a single entry
        singletonMap = new SingletonMap<>("key", "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC (not strictly required)
        singletonMap = null;
    }

    /**
     * Supplies the different map instances required by the parameterised test.
     *
     * @return a stream of arguments: a {@link Supplier} for the map and a description.
     */
    private static Stream<Arguments> provideMapsForPutAll() {
        return Stream.of(// null argument
        Arguments.of((Supplier<Map<String, String>>) null, "Calling putAll with a null argument should throw UnsupportedOperationException"), // empty immutable map
        Arguments.of((Supplier<Map<String, String>>) Collections::emptyMap, "Calling putAll with an empty map should still throw UnsupportedOperationException"), // immutable map with a single entry
        Arguments.of((Supplier<Map<String, String>>) () -> Map.of("key1", "value1"), "Calling putAll with a map containing a single entry should throw UnsupportedOperationException"), // immutable map with multiple entries
        Arguments.of((Supplier<Map<String, String>>) () -> Map.of("k1", "1", "k2", "2", "k3", "3"), "Calling putAll with a map containing multiple entries should throw UnsupportedOperationException"), // mutable HashMap with entries (using double‑brace initialisation for brevity)
        Arguments.of((Supplier<Map<String, String>>) () -> {
            HashMap<String, String> mutable = new HashMap<>();
            mutable.put("a", "A");
            mutable.put("b", "B");
            return mutable;
        }, "Calling putAll with a mutable HashMap that has entries should still throw UnsupportedOperationException"));
    }

    @Test
    void putAll_shouldThrowUnsupportedOperationException() {
        // GIVEN
        Map<String, String> otherMap = new HashMap<>();
        otherMap.put("anotherKey", "anotherValue");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.putAll(otherMap), "putAll must throw UnsupportedOperationException for any input map");
    }

    @Test
    void putAll_withNullMap_shouldThrowUnsupportedOperationException() {
        // GIVEN
        Map<String, String> nullMap = null;
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.putAll(nullMap), "putAll must throw UnsupportedOperationException even when the argument is null");
    }

    /**
     * Executes {@code putAll} with a variety of maps and asserts that an
     * {@link UnsupportedOperationException} is always thrown.
     *
     * @param mapSupplier supplies the map to be passed to {@code putAll};
     *                    a {@code null} supplier represents a {@code null} argument.
     * @param description a short description used in the assertion message.
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("provideMapsForPutAll")
    void putAll_variousInputs_shouldThrowUnsupportedOperationException(Supplier<Map<String, String>> mapSupplier, String description) {
        Map<String, String> map = (mapSupplier == null) ? null : mapSupplier.get();
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.putAll(map), description);
    }

    @Test
    void putAll_selfReference_shouldThrowUnsupportedOperationException() {
        // Passing the same SingletonMap instance to putAll must still fail.
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.putAll(singletonMap), "Passing the SingletonMap instance to its own putAll should throw UnsupportedOperationException");
    }
}
