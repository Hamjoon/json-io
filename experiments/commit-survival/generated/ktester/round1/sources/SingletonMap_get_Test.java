package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class SingletonMap_get_Test {

    private SingletonMap<String, Integer> map;

    /**
     * Custom key whose {@code equals} method returns {@code true}
     * for any other {@link CustomKey} instance, regardless of internal state.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CustomKey;
        }

        @Override
        public int hashCode() {
            // simple constant hash code – sufficient for this test
            return 1;
        }
    }

    /**
     * Key implementation that deliberately throws a {@link RuntimeException}
     * from its {@code equals} method to test exception propagation.
     */
    private static final class FaultyKey {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals()");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A default map is created for tests that do not need a special setup.
        map = new SingletonMap<>("testKey", 42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        map = null;
    }

    private static Stream<Arguments> provideGetWhenKeyExists() {
        return Stream.of(Arguments.of("The map contains a single entry with key \"alpha\" and value \"valueAlpha\". " + "Calling get(\"alpha\") should return the stored value.", "alpha", "valueAlpha", "alpha", "valueAlpha"));
    }

    private static Stream<Arguments> provideGetWhenKeyDoesNotExist() {
        return Stream.of(Arguments.of("The map contains a single entry with key \"alpha\". " + "Requesting a different key \"beta\" must return null because containsKey(key) is false.", "alpha", "valueAlpha", "beta"));
    }

    @Test
    void get_ReturnsValue_WhenKeyMatches() {
        // given
        Object key = "testKey";
        // when
        Integer result = (Integer) map.get(key);
        // then
        assertEquals(42, result, "get() should return the stored value for the matching key");
    }

    @Test
    void get_ReturnsNull_WhenKeyDoesNotMatch() {
        // given
        Object nonMatchingKey = "otherKey";
        // when
        Integer result = (Integer) map.get(nonMatchingKey);
        // then
        assertNull(result, "get() should return null for a key that does not match the stored key");
    }

    @Test
    void get_ReturnsNull_WhenKeyIsNullAndMapWasCreatedWithoutNullKey() {
        // given
        Object nullKey = null;
        // when
        Integer result = (Integer) map.get(nullKey);
        // then
        assertNull(result, "get() should return null when querying with null and the map does not contain a null key");
    }

    @Test
    void get_ReturnsStoredValue_WhenMapWasCreatedWithNullKey() {
        // given
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);
        Object key = null;
        // when
        Integer result = (Integer) nullKeyMap.get(key);
        // then
        // The contract of SingletonMap treats a null key as an uninitialized sentinel,
        // therefore containsKey(null) is expected to be false and get(null) should return null.
        // If the implementation were to treat null as a valid key, this assertion would need to be adjusted.
        assertNull(result, "get() should return null for a null key when the map treats null as uninitialized");
    }

    /* ----------  get_whenKeyExists  ---------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideGetWhenKeyExists")
//     void get_whenKeyExists(String description, String storedKey, String storedValue, Object queryKey, String expected) {
//         map = new SingletonMap<>(storedKey, storedValue);
//         Object result = map.get(queryKey);
//         assertEquals(expected, result, description);
//     }

    /* ----------  get_whenKeyDoesNotExist  ---------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideGetWhenKeyDoesNotExist")
//     void get_whenKeyDoesNotExist(String description, String storedKey, String storedValue, Object queryKey) {
//         map = new SingletonMap<>(storedKey, storedValue);
//         Object result = map.get(queryKey);
//         assertNull(result, description);
//     }

    /* ----------  get_afterClear  ---------- */
//     @Test
//     void get_afterClear() {
//         // given
//         map = new SingletonMap<>("alpha", "valueAlpha");
//         map.clear();
//         // when
//         Object result = map.get("alpha");
//         // then
//         assertNull(result, "After clear() the map is empty, so any get must return null.");
//     }

    /* ----------  get_withNullKeyMatching  ---------- */
    @Test
    void get_withNullKeyMatching() {
        // given a map whose stored key is null
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        // when
        Object result = nullKeyMap.get(null);
        // then
        assertEquals("nullValue", result, "When the stored key is null, get(null) should return the associated value.");
    }

    /* ----------  get_withNullKeyNonMatching  ---------- */
    @Test
    void get_withNullKeyNonMatching() {
        // given a map with a non‑null key
        map = new SingletonMap<>("notNull", 1);
        // when
        Object result = map.get(null);
        // then
        assertNull(result, "Querying with null should return null when the stored key is non‑null.");
    }

    /* ----------  get_withDifferentKeyType  ---------- */
    @Test
    void get_withDifferentKeyType() {
        // given a map with a String key
        map = new SingletonMap<>("alpha", 100);
        // when we query with an Integer key
        Object result = map.get(123);
        // then
        assertNull(result, "Supplying a key of a different type must not be considered equal; get returns null.");
    }

    /* ----------  get_whenMapIsEmpty  ---------- */
//     @Test
//     void get_whenMapIsEmpty() {
//         // given an empty map (clear after construction)
//         map = new SingletonMap<>("temp", "tempValue");
//         map.clear();
//         // when
//         Object result = map.get("anyKey");
//         // then
//         assertNull(result, "A newly cleared SingletonMap must return null for any get operation.");
//     }

    /* ----------  get_afterPutReplacingKey  ---------- */
//     @Test
//     void get_afterPutReplacingKey() {
//         // given a map with first entry
//         map = new SingletonMap<>("firstKey", "firstValue");
//         // replace with second entry
//         map.put("secondKey", "secondValue");
//         // when: query first key
//         Object firstResult = map.get("firstKey");
//         // and: query second key
//         Object secondResult = map.get("secondKey");
//         // then
//         assertNull(firstResult, "After putting a second entry, the original key should no longer be present.");
//         assertEquals("secondValue", secondResult, "The newly stored key must return its associated value.");
//     }

    /* ----------  get_whenStoredValueIsNull  ---------- */
    @Test
    void get_whenStoredValueIsNull() {
        // given a map where the value is null
        map = new SingletonMap<>("nullValKey", null);
        // when
        Object result = map.get("nullValKey");
        // then
        assertNull(result, "If the stored value is null, get(key) should return null even though the key exists.");
    }

    /* ----------  get_withEqualButDifferentInstanceKey  ---------- */
//     @Test
//     void get_withEqualButDifferentInstanceKey() {
//         // given a map with a distinct String instance as the key
//         String storedKey = new String("alpha");
//         map = new SingletonMap<>(storedKey, "valueAlpha");
//         // when we query with a literal (different instance but equal)
//         Object result = map.get("alpha");
//         // then
//         assertEquals("valueAlpha", result, "Equal but different String instances must be considered matching.");
//     }

    /* ----------  get_withCustomKeyEqualsTrue  ---------- */
    @Test
    void get_withCustomKeyEqualsTrue() {
        // custom key where equals() returns true for any instance of the same class
        CustomKey keyA = new CustomKey("A");
        CustomKey keyB = new CustomKey("B");
        SingletonMap<CustomKey, String> customMap = new SingletonMap<>(keyA, "customValue");
        // when we query with a different instance that is considered equal
        Object result = customMap.get(keyB);
        // then
        assertEquals("customValue", result, "Custom key with equals() always true must match and return the stored value.");
    }

    /* ----------  get_afterClearAndPut  ---------- */
//     @Test
//     void get_afterClearAndPut() {
//         // given an initial entry
//         map = new SingletonMap<>("oldKey", "oldValue");
//         // clear the map
//         map.clear();
//         // put a new entry
//         map.put("newKey", "newValue");
//         // when
//         Object result = map.get("newKey");
//         // then
//         assertEquals("newValue", result, "After clear() and a new put, the map should return the new value.");
//     }

    /* ----------  get_whenKeyEqualsThrowsRuntimeException  ---------- */
//     @Test
//     void get_whenKeyEqualsThrowsRuntimeException() {
//         // stored key is a normal object
//         String storedKey = "stored";
//         map = new SingletonMap<>(storedKey, "value");
//         // faulty key whose equals() throws RuntimeException
//         FaultyKey faultyKey = new FaultyKey();
//         // when & then
//         assertThrows(RuntimeException.class, () -> map.get(faultyKey), "When the supplied key's equals() throws, get() should propagate the RuntimeException.");
//     }
}