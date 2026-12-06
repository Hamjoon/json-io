package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_putAll_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private SingletonMap<String, Integer> singletonMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonMap with a single key/value pair.
        singletonMap = new SingletonMap<>("initialKey", 42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps GC and makes sure no test leaks state.
        singletonMap = null;
    }

    /**
     * Supplies the different map arguments used by the parameterized test.
     *
     * @return a stream of {@link Arguments} containing a map and its description
     */
    private static Stream<Arguments> provideMaps() {
        // Empty map
        Map<String, Integer> emptyMap = Collections.emptyMap();
        // Single entry map
        Map<String, Integer> singleEntryMap = Map.of("a", 1);
        // Multiple entries map
        Map<String, Integer> multiEntryMap = Map.of("a", 1, "b", 2, "c", 3);
        // Map with a null key (HashMap permits null keys)
        Map<String, Integer> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, 1);
        // Map with a null value (HashMap permits null values)
        Map<String, Integer> nullValueMap = new HashMap<>();
        nullValueMap.put("key", null);
        // Null argument
        Map<String, Integer> nullMap = null;
        return Stream.of(Arguments.of(emptyMap, "empty map"), Arguments.of(singleEntryMap, "single entry map"), Arguments.of(multiEntryMap, "multiple entries map"), Arguments.of(nullKeyMap, "map with null key"), Arguments.of(nullValueMap, "map with null value"), Arguments.of(nullMap, "null map argument"));
    }

    @ParameterizedTest(name = "putAll should always throw UnsupportedOperationException for {1}")
    @MethodSource("provideMaps")
    void putAll_throwsUnsupportedOperationException(Map<String, Integer> source, String description) {
        // WHEN / THEN: invoking putAll must throw the expected exception
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonMap.putAll(source), "Expected UnsupportedOperationException for " + description);
        // Verify the exception message to ensure the correct code path was hit
        assertEquals("Cannot add items to SingletonMap", exception.getMessage(), "Exception message should match the defined contract");
        // AND: the SingletonMap must remain unchanged after the failed operation
        assertEquals(1, singletonMap.size(), "SingletonMap size should remain 1 after exception");
        assertEquals(42, singletonMap.get("initialKey"), "Original entry must still be present after exception");
    }
}
