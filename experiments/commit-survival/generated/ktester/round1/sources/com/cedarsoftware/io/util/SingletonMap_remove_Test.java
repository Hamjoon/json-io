package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonMap_remove_Test {

    private SingletonMap<String, Integer> singletonMap;

    /**
     * Simple user‑defined class used as a key in one of the test cases.
     */
    static class MyKey {
        // No fields needed – the existence of the class is sufficient.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonMap instance that will be used in each test.
        singletonMap = new SingletonMap<>("key", 42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        singletonMap = null;
    }

    /**
     * Supplies a wide range of key objects covering all groups described in the
     * JSON test case definition.
     *
     * @return a stream of arguments, each containing a single key object
     */
//     static Stream<Arguments> keyProvider() {
//         return Stream.of(// Group 1 – null and basic types
//         Arguments.of((Object) null), Arguments.of("anyString"), Arguments.of(12345), Arguments.of(new Object()), // Group 2 – additional primitive wrappers and booleans
//         Arguments.of(true), Arguments.of(3.14), Arguments.of(new MyKey()), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(MyEnum.VALUE), // Group 3 – further primitive wrappers and numeric types
//         Arguments.of('c'), Arguments.of((short) 10), Arguments.of(10L), Arguments.of((byte) 5), Arguments.of(Float.valueOf(2.5f)), Arguments.of(new BigInteger("12345678901234567890")), Arguments.of(new BigDecimal("12345.6789")), // Group 4 – mutable / collection types
//         Arguments.of(new StringBuilder("builder")), Arguments.of(Arrays.asList(1, 2, 3)), Arguments.of(Collections.emptyMap()), Arguments.of(Collections.emptySet()), Arguments.of(new AtomicInteger(7)), Arguments.of(Optional.of("opt")));
//     }

    @Test
    void remove_ShouldThrowUnsupportedOperationException() {
        // Given: a populated SingletonMap (created in @BeforeEach)
        // When / Then: invoking remove must throw the expected exception.
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.remove("key"));
    }

    @Test
    void remove_WithNonExistingKey_ShouldThrowUnsupportedOperationException() {
        // Given: a SingletonMap with a known key/value pair
        // When / Then: even when the key is not present, the method still throws.
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.remove("anotherKey"));
    }

    /**
     * Parameterized test that iterates over a comprehensive set of key values.
     * For every possible key, {@code remove} must throw {@link UnsupportedOperationException}
     * with the exact message defined by the class.
     *
     * @param key the key to pass to {@code SingletonMap.remove}
     */
    @ParameterizedTest(name = "{index}: remove({0}) throws UnsupportedOperationException")
    @MethodSource("keyProvider")
    void remove_ShouldThrowUnsupportedOperationException_ForVariousKeys(Object key) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.remove(key), "Expected UnsupportedOperationException for key: " + key);
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage(), "Exception message should match the contract");
    }
}