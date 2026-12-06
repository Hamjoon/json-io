package com.cedarsoftware.io.util;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import org.junit.jupiter.api.BeforeEach;
import java.util.Iterator;
import java.util.Set;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SingletonMap_clear_Test {

    private SingletonMap<String, Integer> singletonMap;

    private static final long serialVersionUID = 1L;

    /**
     * Internal delegate that stores the actual entries.
     */
//     private final Map<K, V> delegate = new LinkedHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonMap with a single key/value pair.
        // The concrete values are irrelevant for the clear() behaviour.
        singletonMap = new SingletonMap<>("initialKey", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        singletonMap = null;
    }

    @Test
    @DisplayName("clear() should always throw UnsupportedOperationException")
    void testClearThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear(), "clear() should throw UnsupportedOperationException for SingletonMap");
        assertEquals("Cannot clear SingletonMap", ex.getMessage(), "Exception message must match the contract");
    }

    @Test
    @DisplayName("clear() after put() – exception thrown and map unchanged")
    void testClearAfterPut() {
        // Put an additional entry
        singletonMap.put("newKey", 99);
        // Verify map now contains two entries
        assertEquals(2, singletonMap.size(), "Map should contain two entries before clear()");
        // clear() must throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // State must be unchanged: both entries still present
        assertTrue(singletonMap.containsKey("initialKey"));
        assertTrue(singletonMap.containsKey("newKey"));
        assertEquals(1, singletonMap.get("initialKey"));
        assertEquals(99, singletonMap.get("newKey"));
    }

    @Test
    @DisplayName("clear() after removing the sole entry – exception thrown and map stays empty")
    void testClearAfterRemovalOfSoleEntry() {
        // Remove the only entry that was added in @BeforeEach
        singletonMap.remove("initialKey");
        // Map should now be empty
        assertTrue(singletonMap.isEmpty(), "Map should be empty before clear()");
        // clear() must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Verify map remains empty
        assertTrue(singletonMap.isEmpty(), "Map must remain empty after clear() throws");
    }

    @Test
    @DisplayName("clear() after putAll() – exception thrown and map retains putAll entries")
    void testClearAfterPutAll() {
        // Prepare a regular map with multiple entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 10);
        source.put("b", 20);
        source.put("c", 30);
        // Populate the SingletonMap via putAll
        singletonMap.putAll(source);
        // Verify all entries are present
        assertEquals(4, singletonMap.size(), "SingletonMap should contain original + 3 entries after putAll");
        // clear() must throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Ensure the map still holds every entry
        source.forEach((k, v) -> {
            assertTrue(singletonMap.containsKey(k));
            assertEquals(v, singletonMap.get(k));
        });
        assertTrue(singletonMap.containsKey("initialKey"));
        assertEquals(1, singletonMap.get("initialKey"));
    }

    @Test
    @DisplayName("clear() after entrySet iterator removal – exception thrown and map unchanged")
    void testClearAfterEntrySetRemoval() {
        // Ensure map has a single entry (the one from @BeforeEach)
        assertEquals(1, singletonMap.size());
        // Remove the entry via the entrySet iterator
        Iterator<Map.Entry<String, Integer>> it = singletonMap.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        // Map should now be empty
        assertTrue(singletonMap.isEmpty(), "Map should be empty after entrySet removal");
        // clear() must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Verify map remains empty
        assertTrue(singletonMap.isEmpty(), "Map must stay empty after clear() throws");
    }

    @Test
    @DisplayName("clear() after values collection removal – exception thrown and map unchanged")
    void testClearAfterValuesRemoval() {
        // Add a second entry to make removal via values collection unambiguous
        singletonMap.put("secondKey", 2);
        assertEquals(2, singletonMap.size());
        // Remove the value '1' (corresponding to "initialKey") via the values collection
        boolean removed = singletonMap.values().remove(1);
        assertTrue(removed, "Value 1 should be removed via values().remove");
        // Map should now contain only the second entry
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("secondKey"));
        assertFalse(singletonMap.containsKey("initialKey"));
        // clear() must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Verify the remaining entry is still present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("secondKey"));
        assertEquals(2, singletonMap.get("secondKey"));
    }

    @Test
    @DisplayName("clear() when map holds null key/value – exception thrown and null entry retained")
    void testClearWhenNullKeyAndValue() {
        // Insert a null key with a non‑null value, and a null value with a non‑null key.
        singletonMap.put(null, 999);
        singletonMap.put("nullValueKey", null);
        // Verify the null entries are present
        assertTrue(singletonMap.containsKey(null), "Map should contain null key");
        assertEquals(999, singletonMap.get(null));
        assertTrue(singletonMap.containsKey("nullValueKey"));
        assertNull(singletonMap.get("nullValueKey"));
        // clear() must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear());
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Ensure the null entries are still present after the exception
        assertTrue(singletonMap.containsKey(null));
        assertEquals(999, singletonMap.get(null));
        assertTrue(singletonMap.containsKey("nullValueKey"));
        assertNull(singletonMap.get("nullValueKey"));
    }

    @ParameterizedTest(name = "clear() throws on map with {0} entries")
    @ValueSource(ints = { 0, 1, 5 })
    @DisplayName("clear() always throws irrespective of map size")
    void testClearAlwaysThrows(int extraEntries) {
        // Populate the map with a variable number of extra entries
        for (int i = 0; i < extraEntries; i++) {
            singletonMap.put("k" + i, i);
        }
        // Verify size matches expectation (original entry + extras)
        int expectedSize = 1 + extraEntries;
        assertEquals(expectedSize, singletonMap.size(), "Pre‑condition: map should have expected number of entries");
        // clear() must throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear(), "clear() must always throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Ensure map size is unchanged
        assertEquals(expectedSize, singletonMap.size(), "Map size must remain unchanged after clear() throws");
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         return delegate.size();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(key);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V put(K key, V value) {
//         return delegate.put(key, value);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V remove(Object key) {
//         return delegate.remove(key);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

    /**
     * The {@code clear()} operation is deliberately unsupported for this map.
     *
     * @throws UnsupportedOperationException always, with message "Cannot clear SingletonMap"
     */
//     @Override
//     public void clear() {
//         throw new UnsupportedOperationException("Cannot clear SingletonMap");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        return delegate.equals(o);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return delegate.toString();
    }
}