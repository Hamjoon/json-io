package com.cedarsoftware.io.util;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class SingletonMap_size_Test {

    /**
     * Instance created with the no‑arg constructor – should be empty.
     */
    private SingletonMap<String, Integer> emptyMap;

    /**
     * Instance created with a key/value pair – should contain exactly one entry.
     */
    private SingletonMap<String, Integer> populatedMap;

    /**
     * Marker object used to indicate that the map has not been initialized.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single key stored in the map, or {@link #UNINITIALIZED} if empty.
     */
    private Object key = UNINITIALIZED;

    /**
     * The single value stored in the map (may be {@code null}).
     */
//     private V value;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        emptyMap = new SingletonMap<>();
        populatedMap = new SingletonMap<>("one", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure references are cleared between tests.
        emptyMap = null;
        populatedMap = null;
    }

    @Test
    @DisplayName("size() returns 0 for a newly constructed empty SingletonMap")
    void sizeReturnsZeroWhenUninitialized() {
        // given – emptyMap is created in @BeforeEach
        // when
        int result = emptyMap.size();
        // then
        assertEquals(0, result, "size() should return 0 when the map has not been initialized with a key");
    }

    @Test
    @DisplayName("size() returns 1 for a SingletonMap constructed with a key/value")
    void sizeReturnsOneWhenInitialized() {
        // given – populatedMap is created in @BeforeEach with a key/value pair
        // when
        int result = populatedMap.size();
        // then
        assertEquals(1, result, "size() should return 1 when the map contains a key/value pair");
    }

    @Test
    @DisplayName("size() reflects state after clearing the map")
    void sizeAfterClear() {
        // given – a map that initially has one entry
        assertEquals(1, populatedMap.size(), "pre‑condition: map should start with size 1");
        // when
        populatedMap.clear();
        // then
        assertEquals(0, populatedMap.size(), "size() should return 0 after the map has been cleared");
    }

    @Test
    @DisplayName("size() becomes 1 after putting a new entry into an empty map")
    void sizeAfterPutOnEmpty() {
        // given – emptyMap is empty
        assertEquals(0, emptyMap.size(), "pre‑condition: map should start with size 0");
        // when
        emptyMap.put("key", 42);
        // then
        assertEquals(1, emptyMap.size(), "size() should return 1 after a key/value pair is put into the map");
    }

    @Test
    @DisplayName("size() becomes 1 after putting a null key (allowed) into an empty map")
    void sizeAfterPutNullKey() {
        // given – emptyMap is empty
        assertEquals(0, emptyMap.size(), "pre‑condition: map should start with size 0");
        // when
        emptyMap.put(null, 99);
        // then
        assertEquals(1, emptyMap.size(), "size() should return 1 after a null key/value pair is put into the map");
    }

    @Test
    @DisplayName("size() returns to 0 after put followed by clear")
    void sizeAfterPutThenClear() {
        // given – emptyMap is empty
        emptyMap.put("temp", 123);
        assertEquals(1, emptyMap.size(), "pre‑condition: map should have size 1 after put");
        // when
        emptyMap.clear();
        // then
        assertEquals(0, emptyMap.size(), "size() should return 0 after clearing a map that previously held an entry");
    }

    @Test
    @DisplayName("size() remains 1 when a second entry replaces the first")
    void sizeRemainsOneWhenReplacingEntry() {
        // given – emptyMap with one entry
        emptyMap.put("first", 1);
        assertEquals(1, emptyMap.size(), "pre‑condition: map should have size 1 after first put");
        // when – put a second (different) key/value pair
        emptyMap.put("second", 2);
        // then – size must still be 1 because SingletonMap holds only a single entry
        assertEquals(1, emptyMap.size(), "size() should remain 1 after replacing the existing entry with a new one");
    }

    @ParameterizedTest(name = "[{index}] put({0}, {1}) → expected size {2}")
    @CsvSource({ // description: newly created map, put a normal key/value
    // description: put null key (allowed)
    // description: replace existing entry with another key/value
    "'key', 10, 1", "'', 20, 1", "'key', 30, 1" })
    @DisplayName("Parameterized test for size() after various put operations")
    void sizeParameterizedPut(String key, int value, int expectedSize) {
        // Ensure map starts empty
        assertEquals(0, emptyMap.size(), "pre‑condition: map should start empty");
        // Perform the put operation (null key is represented by empty string in CSV)
        String actualKey = key.isEmpty() ? null : key;
        emptyMap.put(actualKey, value);
        // Verify size matches expectation
        assertEquals(expectedSize, emptyMap.size(), () -> "After put(" + actualKey + ", " + value + "), size() should be " + expectedSize);
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         return key == UNINITIALIZED ? 0 : 1;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void clear() {
//         // Reset to the empty state
//         key = UNINITIALIZED;
//         value = null;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V put(K k, V v) {
//         // Remember the old value (may be null if the map was empty)
//         V old = (size() == 0) ? null : this.value;
//         // Replace the stored entry – a SingletonMap can only ever hold one.
//         this.key = k;
//         this.value = v;
//         return old;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V get(Object k) {
//         if (size() == 0)
//             return null;
//         // Equality check must handle a possible null key.
//         return (key == null ? k == null : key.equals(k)) ? value : null;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean containsKey(Object k) {
//         if (size() == 0)
//             return false;
//         return key == null ? k == null : key.equals(k);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean containsValue(Object v) {
//         if (size() == 0)
//             return false;
//         return value == null ? v == null : value.equals(v);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (size() == 0)
//             return Collections.emptySet();
//         // Create a single immutable entry representing the stored pair.
//         Entry<K, V> entry = new AbstractMap.SimpleImmutableEntry<>((K) key, value);
//         return Collections.singleton(entry);
//     }
}