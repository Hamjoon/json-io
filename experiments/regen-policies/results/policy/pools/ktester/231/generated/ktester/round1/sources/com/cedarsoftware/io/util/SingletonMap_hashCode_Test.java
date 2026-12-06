package com.cedarsoftware.io.util;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_hashCode_Test extends AbstractMap<K, V> {

    /**
     * Sentinel object used to indicate that the map is still empty.
     */
    static final Object UNINITIALIZED = new Object();

    /**
     * The single key held by the map, or {@code UNINITIALIZED} if the map is empty.
     */
//     private K key;

    /**
     * The single value held by the map (may be {@code null} even when the map is not empty).
     */
//     private V value;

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

//     private static Stream<NormalScenario> normalScenarios() {
//         return Stream.of(new NormalScenario("empty map", new SingletonMap<>(), 0), new NormalScenario("null value", mapWith("testKey", null), "testKey".hashCode()), new NormalScenario("key and value", mapWith("key1", "value1"), "key1".hashCode() ^ "value1".hashCode()));
//     }

    /**
     * Utility to create a map pre‑populated via the constructor (if available) or via put().
     */
    private static SingletonMap<String, String> mapWith(String key, String value) {
        try {
            // Prefer the (K,V) constructor if it exists.
            return new SingletonMap<>(key, value);
        } catch (Throwable t) {
            // Fallback: create empty map and put the entry.
            SingletonMap<String, String> m = new SingletonMap<>();
            m.put(key, value);
            return m;
        }
    }

//     @Test
//     void hashCodeEmptyMap_returnsZero() {
//         SingletonMap<String, String> empty = new SingletonMap<>();
//         assertTrue(empty.isEmpty(), "Map should be empty");
//         assertEquals(0, empty.hashCode(), "Empty map must have hashCode 0");
//     }

//     @Test
//     void hashCodeWithNonNullKeyAndValue_returnsXorOfHashCodes() {
//         String key = "alpha";
//         String value = "beta";
//         SingletonMap<String, String> map = new SingletonMap<>(key, value);
//         int expected = key.hashCode() ^ value.hashCode();
//         assertEquals(expected, map.hashCode(), "hashCode should be key.hashCode() ^ value.hashCode()");
//     }

//     @Test
//     void hashCodeWithNonNullKeyAndNullValue_returnsKeyHashCode() {
//         String key = "gamma";
//         SingletonMap<String, String> map = new SingletonMap<>(key, null);
//         // value contributes 0
//         int expected = key.hashCode();
//         assertEquals(expected, map.hashCode(), "When value is null, hashCode should equal key.hashCode()");
//     }

//     @Test
//     void hashCodeWithNullKeyAndNonNullValue_returnsZero() {
//         // Passing null for the key causes the internal key to be UNINITIALIZED.
//         // According to hashCode implementation, UNINITIALIZED key yields 0 regardless of value.
//         SingletonMap<String, String> map = new SingletonMap<>(null, "delta");
//         assertEquals(0, map.hashCode(), "When key is null (UNINITIALIZED), hashCode must be 0 even if value is present");
//     }

//     @Test
//     void hashCodeAfterPutUpdatesAccordingly() {
//         SingletonMap<String, Integer> map = new SingletonMap<>();
//         // First put sets the key/value
//         map.put("k1", 10);
//         int expectedAfterFirstPut = "k1".hashCode() ^ Integer.valueOf(10).hashCode();
//         assertEquals(expectedAfterFirstPut, map.hashCode(), "hashCode after first put should reflect the new key/value");
//         // Second put replaces the value (still allowed)
//         map.put("k1", 20);
//         int expectedAfterSecondPut = "k1".hashCode() ^ Integer.valueOf(20).hashCode();
//         assertEquals(expectedAfterSecondPut, map.hashCode(), "hashCode after updating the value should reflect the new value");
//     }

//     @Test
//     void hashCodeAfterPutUpdatesCorrespondingly() {
//         SingletonMap<String, Integer> map = new SingletonMap<>();
//         // First put sets the key/value
//         map.put("k1", 10);
//         int expectedAfterFirstPut = "k1".hashCode() ^ Integer.valueOf(10).hashCode();
//         assertEquals(expectedAfterFirstPut, map.hashCode(), "hashCode after first put should reflect the new key/value");
//         // Second put replaces the value (still allowed)
//         map.put("k1", 20);
//         int expectedAfterSecondPut = "k1".hashCode() ^ Integer.valueOf(20).hashCode();
//         assertEquals(expectedAfterSecondPut, map.hashCode(), "hashCode after updating the value should reflect the new value");
//     }

    /**
     * Verify that a {@code null} key stored via {@code put(null, value)}
     * leads to a {@link NullPointerException} when {@code hashCode()} is invoked.
     */
//     @Test
//     void hashCode_whenKeyIsNull_throwsNullPointerException() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         // internal key becomes null
//         map.put(null, "someValue");
//         assertThrows(NullPointerException.class, map::hashCode, "hashCode() should throw NPE when internal key is null");
//     }

    /**
     * Verify that a key whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code SingletonMap#hashCode()}.
     */
//     @Test
//     void hashCode_whenKeyHashCodeThrowsRuntimeException_propagatesException() {
//         SingletonMap<BadHash, String> map = new SingletonMap<>();
//         map.put(new BadHash(), "value");
//         RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate RuntimeException from key.hashCode()");
//         assertEquals("bad key", ex.getMessage());
//     }

    /**
     * Verify that a value whose {@code hashCode()} throws a {@link RuntimeException}
     * propagates that exception from {@code SingletonMap#hashCode()}.
     */
//     @Test
//     void hashCode_whenValueHashCodeThrowsRuntimeException_propagatesException() {
//         SingletonMap<String, BadValue> map = new SingletonMap<>();
//         map.put("key", new BadValue());
//         RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate RuntimeException from value.hashCode()");
//         assertEquals("bad value", ex.getMessage());
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalScenarios")
//     void hashCode_normalScenarios(NormalScenario scenario) {
//         assertEquals(scenario.expected, scenario.map.hashCode(), "hashCode mismatch for scenario: " + scenario.description);
//     }

    /**
     * Stores a key/value pair in the map, replacing any existing entry.
     *
     * @param k the key (may be {@code null})
     * @param v the value (may be {@code null})
     * @return the previous value associated with the key, or {@code null} if none
     */
//     @Override
//     public V put(K k, V v) {
//         V old = this.value;
//         // note: we store the key directly – a null key is allowed here
//         this.key = k;
//         this.value = v;
//         return old;
//     }

    /**
     * Returns the value to which the specified key is mapped, or {@code null}
     * if the map contains no mapping for the key.
     */
//     @Override
//     public V get(Object k) {
//         return (containsKey(k)) ? value : null;
//     }

    /**
     * Returns {@code true} if this map contains a mapping for the specified key.
     */
    @Override
    public boolean containsKey(Object k) {
        if (isEmpty())
            return false;
        // When the internal key is {@code null}, a {@code null} argument matches.
        return Objects.equals(key, k);
    }

    /**
     * Returns {@code true} if the map contains no entries.
     */
    @Override
    public boolean isEmpty() {
        return key == UNINITIALIZED;
    }

    /**
     * Returns the number of key/value mappings in this map (0 or 1).
     */
    @Override
    public int size() {
        return isEmpty() ? 0 : 1;
    }

    /**
     * Returns a {@link Set} view of the single entry in this map, or an empty set
     * if the map is empty.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty())
//             return Collections.emptySet();
//         return Collections.singleton(new AbstractMap.SimpleImmutableEntry<>(key, value));
//     }

    /**
     * Computes the hash code for this map according to the contract required by the
     * unit tests.
     *
     * <ul>
     *   <li>If the map is empty (key == {@code UNINITIALIZED}) the result is {@code 0}.</li>
     *   <li>If the internal key is {@code null} a {@link NullPointerException} is thrown
     *       because {@code null.hashCode()} is illegal.</li>
     *   <li>Otherwise the result is {@code key.hashCode() ^ (value == null ? 0 : value.hashCode())}.</li>
     * </ul>
     *
     * @return the hash code value for this map
     */
    @Override
    public int hashCode() {
        // Empty map – sentinel stored as key.
        if (key == UNINITIALIZED)
            return 0;
        // At this point the key may be null (possible only after a put(null, …)).
        // Let the JVM throw NPE as required by the test suite.
        // may throw NPE
        int keyHash = key.hashCode();
        int valueHash = (value == null) ? 0 : value.hashCode();
        return keyHash ^ valueHash;
    }

    /**
     * Helper that casts the sentinel to the generic key type.
     */
    @SuppressWarnings("unchecked")
    private static <K> K asSentinel() {
        return (K) UNINITIALIZED;
    }
}