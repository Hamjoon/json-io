package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SingletonMap_get_Test {

    private SingletonMap<String, String> mapWithEntry;

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> mapWithNullKey;

    @BeforeEach
    void setupBeforeEach() {
        // Map that contains a single entry ("key1" -> "value1")
        mapWithEntry = new SingletonMap<>("key1", "value1");
        // Map created with the no‑arg constructor – should be empty
        emptyMap = new SingletonMap<>();
        // Map constructed with a null key – lookup with null must return the stored value
        mapWithNullKey = new SingletonMap<>(null, "nullValue");
    }

    private static Stream<Arguments> presentKeyProvider() {
        return Stream.of(// Case 1 – same instance as the stored key
        Arguments.of("Exact same key instance should return the value", new SingletonMap<>("testKey", "testValue"), "testKey", "testValue"), // Case 2 – different String instance but equal content
        Arguments.of("Equal but distinct String object should return the value", new SingletonMap<>("testKey", "testValue"), new String("testKey"), "testValue"), // Case 3 – map constructed with a null key; lookup with null should match
        Arguments.of("Null key stored and looked up with null should return the associated value", new SingletonMap<>(null, "nullKeyValue"), null, "nullKeyValue"));
    }

    private static Stream<Arguments> absentKeyProvider() {
        return Stream.of(Arguments.of("Lookup with a different key should return null", new SingletonMap<>("testKey", "testValue"), "otherKey"));
    }

    @Test
    void get_ReturnsValue_WhenKeyMatches() {
        // given
        String key = "key1";
        // when
        String result = mapWithEntry.get(key);
        // then
        assertEquals("value1", result, "get() should return the stored value when the key matches");
    }

    @Test
    void get_ReturnsNull_WhenKeyDoesNotMatch() {
        // given
        String nonExistingKey = "differentKey";
        // when
        String result = mapWithEntry.get(nonExistingKey);
        // then
        assertNull(result, "get() should return null when the key is not present");
    }

    @Test
    void get_ReturnsNull_OnEmptyMap() {
        // given
        String anyKey = "any";
        // when
        String result = emptyMap.get(anyKey);
        // then
        assertNull(result, "get() on an empty SingletonMap should always return null");
    }

    @Test
    void get_ReturnsNull_WhenKeyIsNullAndStoredKeyIsNull() {
        // The constructor replaces a null key with an internal sentinel,
        // therefore containsKey(null) is expected to be false.
        // given
        Object nullKey = null;
        // when
        String result = mapWithNullKey.get(nullKey);
        // then
        assertNull(result, "get(null) should return null when the stored key was originally null");
    }

    @Test
    void get_ReturnsValue_WhenKeyIsSameObjectReference() {
        // given
        // distinct object but equal content
        String key = new String("key1");
        // when
        String result = mapWithEntry.get(key);
        // then
        assertEquals("value1", result, "get() should use equals() to match keys, not reference equality");
    }

    /**
     * Group: "SingletonMap.get - key is present"
     *
     * <p>All cases expect {@code get()} to return the stored value.</p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("presentKeyProvider")
    void get_ReturnsValue_WhenKeyIsPresent(String description, SingletonMap<String, String> map, Object lookupKey, String expected) {
        // when
        String actual = map.get(lookupKey);
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Group: "SingletonMap.get - key not present"
     *
     * <p>The lookup key does not match the stored key, so {@code get()} must return {@code null}.</p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("absentKeyProvider")
    void get_ReturnsNull_WhenKeyIsAbsent(String description, SingletonMap<String, String> map, Object lookupKey) {
        // when
        String actual = map.get(lookupKey);
        // then
        assertNull(actual, description);
    }

    /**
     * Group: "SingletonMap.get - null key not allowed"
     *
     * <p>When the map was created with a non‑null key, calling {@code get(null)}
     * is expected to throw {@link NullPointerException} according to the
     * {@link java.util.Map} contract.</p>
     */
    @Test
    void get_ThrowsNullPointerException_WhenNullKeyNotAllowed() {
        // given – map with a regular (non‑null) key
        SingletonMap<String, String> map = new SingletonMap<>("someKey", "someValue");
        // when / then
        assertThrows(NullPointerException.class, () -> map.get(null), "Calling get(null) on a map that does not accept null keys should throw NPE");
    }

    @Test
    void get_ReturnsValue_WhenKeyIsNullAndStoredKeyIsNull() {
        // The map was constructed with a null key; lookup with null must return the stored value.
        // given
        Object nullKey = null;
        // when
        String result = mapWithNullKey.get(nullKey);
        // then
        assertEquals("nullValue", result, "get(null) should return the stored value when the map was created with a null key");
    }

    /**
     * Group: "SingletonMap.get - null key not allowed"
     *
     * <p>When the map was created with a non‑null key, calling {@code get(null)}
     * should simply return {@code null} (no {@link NullPointerException} is required by the {@link java.util.Map} contract).</p>
     */
    @Test
    void get_ReturnsNull_WhenNullKeyNotAllowed() {
        // given – map with a regular (non‑null) key
        SingletonMap<String, String> map = new SingletonMap<>("someKey", "someValue");
        // when / then
        assertNull(map.get(null), "Calling get(null) on a map that does not contain a null key should return null");
    }
}
