package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_hashCode_Test {

    /**
     * Helper class whose {@code hashCode()} deliberately throws a {@link RuntimeException}.
     */
    private static final class BadHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Helper class whose {@code hashCode()} deliberately throws a {@link RuntimeException}.
     */
    private static final class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Simple holder for a parameterized test case.
     */
    private static final class NormalScenario {

        final String description;

        final SingletonMap<String, String> map;

        final int expected;

        NormalScenario(String description, SingletonMap<String, String> map, int expected) {
            this.description = description;
            this.map = map;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static Stream<NormalScenario> normalScenarios() {
        return Stream.of(new NormalScenario("empty map", new SingletonMap<>(), 0), new NormalScenario("null value", mapWith("testKey", null), "testKey".hashCode()), new NormalScenario("key and value", mapWith("key1", "value1"), "key1".hashCode() ^ "value1".hashCode()));
    }

    /**
     * Utility to create a map pre‑populated via the constructor (if available) or via put().
     */
    private static SingletonMap<String, String> mapWith(String key, String value) {
        // Prefer the constructor that accepts key/value if it exists; otherwise use put().
        try {
            // Attempt to use the (K,V) constructor via reflection to avoid compile‑time dependency.
            return new SingletonMap<>(key, value);
        } catch (Throwable t) {
            // Fallback: create empty map and put the entry.
            SingletonMap<String, String> m = new SingletonMap<>();
            m.put(key, value);
            return m;
        }
    }

    @Test
    void hashCodeEmptyMap_returnsZero() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertTrue(empty.isEmpty(), "Map should be empty");
        assertEquals(0, empty.hashCode(), "Empty map must have hashCode 0");
    }

    @Test
    void hashCodeWithNonNullKeyAndValue_returnsXorOfHashCodes() {
        String key = "alpha";
        String value = "beta";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode(), "hashCode should be key.hashCode() ^ value.hashCode()");
    }

    @Test
    void hashCodeWithNonNullKeyAndNullValue_returnsKeyHashCode() {
        String key = "gamma";
        SingletonMap<String, String> map = new SingletonMap<>(key, null);
        // The constructor treats a null value as UNINITIALIZED, but the hashCode logic
        // treats a null value as 0, so the result should be just the key's hash.
        // value contributes 0
        int expected = key.hashCode();
        assertEquals(expected, map.hashCode(), "When value is null, hashCode should equal key.hashCode()");
    }

    @Test
    void hashCodeWithNullKeyAndNonNullValue_returnsZero() {
        // Passing null for the key causes the internal key to be UNINITIALIZED.
        // According to hashCode implementation, UNINITIALIZED key yields 0 regardless of value.
        SingletonMap<String, String> map = new SingletonMap<>(null, "delta");
        assertEquals(0, map.hashCode(), "When key is null (UNINITIALIZED), hashCode must be 0 even if value is present");
    }

    @Test
    void hashCodeAfterPutUpdatesAccordingly() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // First put sets the key/value
        map.put("k1", 10);
        int expectedAfterFirstPut = "k1".hashCode() ^ Integer.valueOf(10).hashCode();
        assertEquals(expectedAfterFirstPut, map.hashCode(), "hashCode after first put should reflect the new key/value");
        // Second put replaces the value (still allowed)
        map.put("k1", 20);
        int expectedAfterSecondPut = "k1".hashCode() ^ Integer.valueOf(20).hashCode();
        assertEquals(expectedAfterSecondPut, map.hashCode(), "hashCode after updating the value should reflect the new value");
    }

    @Test
    void hashCodeAfterPutUpdatesCorrespondingly() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // First put sets the key/value
        map.put("k1", 10);
        int expectedAfterFirstPut = "k1".hashCode() ^ Integer.valueOf(10).hashCode();
        assertEquals(expectedAfterFirstPut, map.hashCode(), "hashCode after first put should reflect the new key/value");
        // Second put replaces the value (still allowed)
        map.put("k1", 20);
        int expectedAfterSecondPut = "k1".hashCode() ^ Integer.valueOf(20).hashCode();
        assertEquals(expectedAfterSecondPut, map.hashCode(), "hashCode after updating the value should reflect the new value");
    }

    /**
     * Verify that a {@code null} key stored via {@code put(null, value)}
     * leads to a {@link NullPointerException} when {@code hashCode()} is invoked.
     */
    @Test
    void hashCode_whenKeyIsNull_throwsNullPointerException() {
        SingletonMap<String, String> map = new SingletonMap<>();
        // internal key becomes null
        map.put(null, "someValue");
        assertThrows(NullPointerException.class, map::hashCode, "hashCode() should throw NPE when internal key is null");
    }

    /**
     * Verify that a key whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code SingletonMap#hashCode()}.
     */
    @Test
    void hashCode_whenKeyHashCodeThrowsRuntimeException_propagatesException() {
        SingletonMap<BadHash, String> map = new SingletonMap<>();
        map.put(new BadHash(), "value");
        RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate RuntimeException from key.hashCode()");
        assertEquals("bad key", ex.getMessage());
    }

    /**
     * Verify that a value whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code SingletonMap#hashCode()}.
     */
    @Test
    void hashCode_whenValueHashCodeThrowsRuntimeException_propagatesException() {
        SingletonMap<String, BadValue> map = new SingletonMap<>();
        map.put("key", new BadValue());
        RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate RuntimeException from value.hashCode()");
        assertEquals("bad value", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalScenarios")
    void hashCode_normalScenarios(NormalScenario scenario) {
        assertEquals(scenario.expected, scenario.map.hashCode(), "hashCode mismatch for scenario: " + scenario.description);
    }
}
