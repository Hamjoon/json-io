package com.cedarsoftware.io.util;

import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map.Entry;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class SingletonMap_clear_Test {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    private static final long serialVersionUID = 1L;

//     private final K key;

//     private final V value;

    private final boolean empty;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        singletonMap = new SingletonMap<>("key", "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up references to help GC (not strictly required)
        emptyMap = null;
        singletonMap = null;
    }

    @Test
    void clearOnEmptyMapThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() should throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Verify that the map state is still empty after the exception
        assertTrue(emptyMap.isEmpty());
        assertEquals(0, emptyMap.size());
    }

    @Test
    void clearOnNonEmptyMapThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() should throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonMap", ex.getMessage());
        // Verify that the map still contains its original entry after the exception
        assertFalse(singletonMap.isEmpty());
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
        assertEquals("value", singletonMap.get("key"));
    }

    @Test
    void clearAfterPutAttemptThrowsUnsupportedOperationException() {
        // ---- empty map ----------------------------------------------------
        try {
            emptyMap.put("newKey", "newValue");
        } catch (UnsupportedOperationException ignored) {
            // put() is expected to be unsupported; we only care that clear() still fails
        }
        UnsupportedOperationException exEmpty = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() after a put() attempt on an empty map must throw");
        assertEquals("Cannot clear SingletonMap", exEmpty.getMessage());
        assertTrue(emptyMap.isEmpty(), "Empty map must remain empty after failed put and clear");
        // ---- singleton map ------------------------------------------------
        try {
            singletonMap.put("anotherKey", "anotherValue");
        } catch (UnsupportedOperationException ignored) {
        }
        UnsupportedOperationException exSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() after a put() attempt on a singleton map must throw");
        assertEquals("Cannot clear SingletonMap", exSingleton.getMessage());
        // original entry must still be present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
        assertEquals("value", singletonMap.get("key"));
    }

    @Test
    void clearAfterRemoveAttemptThrowsUnsupportedOperationException() {
        // ---- empty map ----------------------------------------------------
        // no‑op, should not affect state
        emptyMap.remove("anyKey");
        UnsupportedOperationException exEmpty = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() after a remove() attempt on an empty map must throw");
        assertEquals("Cannot clear SingletonMap", exEmpty.getMessage());
        assertTrue(emptyMap.isEmpty());
        // ---- singleton map ------------------------------------------------
        // attempt to remove a *different* key so the original entry stays intact
        singletonMap.remove("nonexistent");
        UnsupportedOperationException exSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() after a remove() attempt on a singleton map must throw");
        assertEquals("Cannot clear SingletonMap", exSingleton.getMessage());
        // original entry must still be present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
    }

    @Test
    void clearAfterPutAllAttemptThrowsUnsupportedOperationException() {
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");
        // ---- empty map ----------------------------------------------------
        try {
            emptyMap.putAll(other);
        } catch (UnsupportedOperationException ignored) {
            // putAll may be unsupported; regardless, clear() must still fail
        }
        UnsupportedOperationException exEmpty = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() after a putAll() attempt on an empty map must throw");
        assertEquals("Cannot clear SingletonMap", exEmpty.getMessage());
        assertTrue(emptyMap.isEmpty());
        // ---- singleton map ------------------------------------------------
        try {
            singletonMap.putAll(other);
        } catch (UnsupportedOperationException ignored) {
        }
        UnsupportedOperationException exSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() after a putAll() attempt on a singleton map must throw");
        assertEquals("Cannot clear SingletonMap", exSingleton.getMessage());
        // original entry must still be present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
    }

    @Test
    void clearAfterReadOnlyOperationsThrowsUnsupportedOperationException() {
        // ---- empty map ----------------------------------------------------
        int sizeBefore = emptyMap.size();
        boolean emptyBefore = emptyMap.isEmpty();
        UnsupportedOperationException exEmpty = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() after read‑only operations on an empty map must throw");
        assertEquals("Cannot clear SingletonMap", exEmpty.getMessage());
        assertEquals(sizeBefore, emptyMap.size());
        assertEquals(emptyBefore, emptyMap.isEmpty());
        // ---- singleton map ------------------------------------------------
        int sizeBeforeSingleton = singletonMap.size();
        boolean emptyBeforeSingleton = singletonMap.isEmpty();
        // also call entrySet() to ensure iteration works
        singletonMap.entrySet().forEach(entry -> {
            assertNotNull(entry.getKey());
            assertNotNull(entry.getValue());
        });
        UnsupportedOperationException exSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() after read‑only operations on a singleton map must throw");
        assertEquals("Cannot clear SingletonMap", exSingleton.getMessage());
        assertEquals(sizeBeforeSingleton, singletonMap.size());
        assertEquals(emptyBeforeSingleton, singletonMap.isEmpty());
    }

    @Test
    void clearAfterEntrySetIterationThrowsUnsupportedOperationException() {
        // ---- empty map ----------------------------------------------------
        for (Map.Entry<String, String> e : emptyMap.entrySet()) {
            // loop body intentionally empty – just exercising the iterator
        }
        UnsupportedOperationException exEmpty = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "clear() after iterating entrySet() on an empty map must throw");
        assertEquals("Cannot clear SingletonMap", exEmpty.getMessage());
        assertTrue(emptyMap.isEmpty());
        // ---- singleton map ------------------------------------------------
        for (Map.Entry<String, String> e : singletonMap.entrySet()) {
            assertEquals("key", e.getKey());
            assertEquals("value", e.getValue());
        }
        UnsupportedOperationException exSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "clear() after iterating entrySet() on a singleton map must throw");
        assertEquals("Cannot clear SingletonMap", exSingleton.getMessage());
        // verify the original entry is still present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
    }

    @Test
    void repeatedClearCallsAlwaysThrowUnsupportedOperationException() {
        // First call – should throw
        UnsupportedOperationException first = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "First clear() call must throw");
        assertEquals("Cannot clear SingletonMap", first.getMessage());
        // Second call – also must throw
        UnsupportedOperationException second = assertThrows(UnsupportedOperationException.class, emptyMap::clear, "Second clear() call must also throw");
        assertEquals("Cannot clear SingletonMap", second.getMessage());
        // Verify map state remains unchanged after both attempts
        assertTrue(emptyMap.isEmpty());
        // Repeat the same sequence for the singleton map
        UnsupportedOperationException firstSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "First clear() call on singleton map must throw");
        assertEquals("Cannot clear SingletonMap", firstSingleton.getMessage());
        UnsupportedOperationException secondSingleton = assertThrows(UnsupportedOperationException.class, singletonMap::clear, "Second clear() call on singleton map must also throw");
        assertEquals("Cannot clear SingletonMap", secondSingleton.getMessage());
        // Original entry must still be present
        assertEquals(1, singletonMap.size());
        assertTrue(singletonMap.containsKey("key"));
    }

//     @Override
//     public int size() {
//         return empty ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return empty;
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return !empty && key.equals(k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return !empty && (value == null ? v == null : value.equals(v));
//     }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

//     @Override
//     public Set<K> keySet() {
//         return empty ? Collections.emptySet() : Collections.singleton(key);
//     }

//     @Override
//     public Set<V> values() {
//         return empty ? Collections.emptySet() : Collections.singleton(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (empty) {
//             return Collections.emptySet();
//         }
//         Entry<K, V> entry = new AbstractMap.SimpleImmutableEntry<>(key, value);
//         return Collections.singleton(entry);
//     }

//     @Override
//     public V put(K k, V v) {
//         throw new UnsupportedOperationException("Cannot put item into SingletonMap");
//     }

//     @Override
//     public V remove(Object k) {
//         // Removal is defined as a no‑op – it never changes the map and never throws.
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         throw new UnsupportedOperationException("Cannot putAll into SingletonMap");
//     }

//     @Override
//     public void clear() {
//         throw new UnsupportedOperationException("Cannot clear SingletonMap");
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> other = (Map<?, ?>) o;
        return this.entrySet().equals(other.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return empty ? "{}" : "{" + key + "=" + value + "}";
    }
}