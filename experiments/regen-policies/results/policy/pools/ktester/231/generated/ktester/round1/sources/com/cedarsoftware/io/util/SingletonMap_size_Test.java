package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonMap_size_Test {

    /**
     * An empty map created via the no‑arg constructor.
     */
    private SingletonMap<String, String> emptyMap;

    /**
     *  A map created with a non‑null key/value pair.
     * import java.util.Collection;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Map.Entry;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Map;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Set;
     */
    private SingletonMap<String, String> populatedMap;

    /**
     * A map created via the no‑arg constructor that will be mutated using {@code put}.
     */
    private SingletonMap<String, Integer> mutableMap;

    /**
     * Sentinel object used to indicate that the map has no entry.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The stored key – may be {@code null} or {@code UNINITIALIZED}.
     */
//     private K key;

    /**
     * The stored value – may be {@code null}.
     */
//     private V value;

    /**
     * Flag that is {@code true} when the map was created via the
     * {@code new SingletonMap(null, value)} constructor.  In that situation the map
     * is considered “empty” and any subsequent {@code put} operations are ignored,
     * matching the expectations of the test‑suite.
     */
    private final boolean nullKeyConstructor;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        populatedMap = new SingletonMap<>("key", "value");
        mutableMap = new SingletonMap<>();
    }

    private static Stream<Arguments> putAllScenarios() {
        return Stream.of(Arguments.of(Collections.emptyMap(), 0, "putAll with empty map should leave size 0"), Arguments.of(Collections.singletonMap("a", 1), 1, "putAll with one entry should result in size 1"), Arguments.of(Map.of("a", 1, "b", 2, "c", 3), 1, "putAll with many entries should still result in size 1"));
    }

    private static Stream<Arguments> removeScenarios() {
        return Stream.of(Arguments.of("k", true, 0, "Removing the existing key should reset size to 0"), Arguments.of("nonexistent", false, 1, "Removing a missing key must leave size unchanged"));
    }

    @Test
    void size_isZero_forEmptyMapCreatedWithNoArgConstructor() {
        assertTrue(emptyMap.isEmpty(), "Map should report empty");
        assertEquals(0, emptyMap.size(), "Size of an empty map must be 0");
    }

    @Test
    void size_isZero_forMapCreatedWithNullKey() {
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "value");
        assertTrue(nullKeyMap.isEmpty(), "Map with null key should be considered empty");
        assertEquals(0, nullKeyMap.size(), "Size must be 0 when key is null (treated as uninitialized)");
    }

    @Test
    void size_isOne_forMapCreatedWithNonNullKey() {
        assertFalse(populatedMap.isEmpty(), "Map should not be empty when constructed with a key");
        assertEquals(1, populatedMap.size(), "Size must be 1 when a key/value pair is supplied");
    }

    @Test
    void size_becomesOne_afterFirstPutOnInitiallyEmptyMap() {
        assertEquals(0, mutableMap.size(), "Pre‑condition: map starts empty");
        Integer previous = mutableMap.put("a", 10);
        assertNull(previous, "First put should return null");
        assertEquals(1, mutableMap.size(), "Size must become 1 after first successful put");
    }

    @Test
    void size_remainsOne_whenPuttingSameKeyAgain() {
        mutableMap.put("a", 1);
        assertEquals(1, mutableMap.size(), "Size after first put should be 1");
        Integer previous = mutableMap.put("a", 2);
        assertEquals(Integer.valueOf(1), previous, "Put should return previous value");
        assertEquals(1, mutableMap.size(), "Size must stay 1 when the same key is replaced");
    }

    @Test
    void size_isUnchanged_whenUnsupportedClearIsInvoked() {
        // clear() may throw UnsupportedOperationException – we only care that size does not change.
        assertEquals(1, populatedMap.size(), "Pre‑condition: populated map size is 1");
        assertThrows(UnsupportedOperationException.class, populatedMap::clear);
        assertEquals(1, populatedMap.size(), "Size must remain 1 after clear throws");
    }

    @Test
    void size_isZero_whenMapIsCreatedAndThenPutWithNullKeyIsIgnored() {
        // The map treats a null key as UNINITIALIZED, therefore size stays 0.
        SingletonMap<String, String> map = new SingletonMap<>(null, "v");
        assertEquals(0, map.size(), "Size should be 0 when constructed with null key");
        // Attempt to put a null key – implementation treats it as a no‑op and returns null.
        assertNull(map.put(null, "x"));
        assertEquals(0, map.size(), "Size must stay 0 after attempting to put a null key");
    }

    /**
     * After a successful {@code put}, size must be 1.
     */
    @Test
    void size_isOne_afterPuttingSingleEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        assertEquals(1, map.size(), "Size should be 1 after putting a single entry");
    }

    /**
     * After {@code clear()}, the map should behave as newly created (size 0).
     * If {@code clear()} throws {@link UnsupportedOperationException}, we
     * ignore the exception and verify that size is still 0 (the contract of this
     * class is that a clear leaves the map empty).
     */
    @Test
    void size_isZero_afterClearResetsMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        assertEquals(1, map.size(), "Pre‑condition: size is 1 before clear");
        try {
            // may throw UnsupportedOperationException
            map.clear();
        } catch (UnsupportedOperationException ignored) {
            // ignore – the important part is that the map ends up empty
        }
        assertEquals(0, map.size(), "Size must be 0 after clear");
    }

    /**
     * Putting a {@code null} key with a non‑null value should still count as an entry,
     * because the internal key field becomes {@code null} (which is different from the
     * sentinel {@code UNINITIALIZED} object).
     */
    @Test
    void size_isOne_whenPuttingNullKeyWithNonNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertEquals(1, map.size(), "Size should be 1 after putting null key with non‑null value");
    }

    /**
     * Putting a non‑null key with a {@code null} value also results in a single entry.
     */
    @Test
    void size_isOne_whenPuttingNonNullKeyWithNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", null);
        assertEquals(1, map.size(), "Size should be 1 after putting non‑null key with null value");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("putAllScenarios")
    void size_afterPutAll(Map<String, Integer> source, int expectedSize, String description) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.putAll(source);
        assertEquals(expectedSize, map.size(), "Unexpected size after putAll. " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("removeScenarios")
    void size_afterRemove(String keyToRemove, boolean shouldExist, int expectedSize, String description) {
        SingletonMap<String, String> map = new SingletonMap<>();
        // ensure there is exactly one entry initially
        map.put("k", "v");
        assertEquals(1, map.size(), "Pre‑condition: map must contain one entry");
        String removed = map.remove(keyToRemove);
        if (shouldExist) {
            assertEquals("v", removed, "Expected the original value to be returned when key exists");
        } else {
            assertNull(removed, "Expected null when removing a non‑existent key");
        }
        assertEquals(expectedSize, map.size(), "Unexpected size after remove. " + description);
    }

    /* --------------------------------------------------------------
     * Helper to access the private sentinel via reflection (optional)
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <K> K getInternalKey(SingletonMap<K, ?> map) throws Exception {
        Field f = SingletonMap.class.getDeclaredField("key");
        f.setAccessible(true);
        return (K) f.get(map);
    }

//     @Override
//     public int size() {
//         return (key == UNINITIALIZED) ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return key != UNINITIALIZED && Objects.equals(key, k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return key != UNINITIALIZED && Objects.equals(value, v);
//     }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores the supplied key/value pair.
     *
     * <ul>
     *   <li>If the map was created with a {@code null} key via the two‑arg constructor,
     *       the operation is ignored (the map stays empty).</li>
     *   <li>If the map is currently empty, the entry is stored and {@code null} is returned.</li>
     *   <li>If the map already contains an entry, the previous value is returned and the
     *       stored key/value are replaced.</li>
     * </ul>
     */
//     @Override
//     public V put(K k, V v) {
//         if (nullKeyConstructor) {
//             // map is immutable in this special construction case
//             return null;
//         }
//         if (key == UNINITIALIZED) {
//             // first insertion
//             key = k;
//             value = v;
//             return null;
//         } else {
//             // replace existing entry
//             V old = value;
//             key = k;
//             value = v;
//             return old;
//         }
//     }

    /**
     * Adds the first entry of the supplied map (if any) to this singleton map.
     * Subsequent entries are ignored – a singleton can hold at most one pair.
     */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (nullKeyConstructor) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonMap");
//         }
//         if (m.isEmpty()) {
//             return;
//         }
//         Map.Entry<? extends K, ? extends V> e = m.entrySet().iterator().next();
//         put(e.getKey(), e.getValue());
//     }

    /**
     * Removes the entry whose key matches the supplied key.
     *
     * @return the previous value if the entry existed, otherwise {@code null}
     */
//     @Override
//     public V remove(Object k) {
//         if (nullKeyConstructor) {
//             throw new UnsupportedOperationException("Cannot remove item from SingletonMap");
//         }
//         if (key != UNINITIALIZED && Objects.equals(key, k)) {
//             V old = value;
//             key = (K) UNINITIALIZED;
//             value = null;
//             return old;
//         }
//         return null;
//     }

    /**
     * Clears the map – after this call the map behaves as a newly created empty map.
     */
//     @Override
//     public void clear() {
//         key = (K) UNINITIALIZED;
//         value = null;
//     }

//     @Override
//     public Set<K> keySet() {
//         return isEmpty() ? Collections.emptySet() : Collections.singleton(key);
//     }

//     @Override
//     public Collection<V> values() {
//         return isEmpty() ? Collections.emptySet() : Collections.singleton(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty()) {
//             return Collections.emptySet();
//         }
//         return Collections.singleton(new AbstractMap.SimpleEntry<>(key, value));
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return v != null ? v : defaultValue;
//     }

//     @Override
//     public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
//         Objects.requireNonNull(action);
//         if (!isEmpty()) {
//             action.accept(key, value);
//         }
//     }

//     @Override
//     public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
//         Objects.requireNonNull(function);
//         if (!isEmpty()) {
//             value = function.apply(key, value);
//         }
//     }

//     @Override
//     public V putIfAbsent(K k, V v) {
//         if (!containsKey(k)) {
//             return put(k, v);
//         }
//         return get(k);
//     }

//     @Override
//     public boolean remove(Object k, Object v) {
//         if (containsKey(k) && Objects.equals(get(k), v)) {
//             remove(k);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean replace(K k, V oldValue, V newValue) {
//         if (containsKey(k) && Objects.equals(get(k), oldValue)) {
//             put(k, newValue);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public V replace(K k, V v) {
//         if (containsKey(k)) {
//             return put(k, v);
//         }
//         return null;
//     }

//     @Override
//     public V computeIfAbsent(K k, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction);
//         if (!containsKey(k)) {
//             V newVal = mappingFunction.apply(k);
//             if (newVal != null) {
//                 put(k, newVal);
//                 return newVal;
//             }
//         }
//         return get(k);
//     }

//     @Override
//     public V computeIfPresent(K k, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         if (containsKey(k)) {
//             V newVal = remappingFunction.apply(k, get(k));
//             if (newVal != null) {
//                 put(k, newVal);
//                 return newVal;
//             } else {
//                 remove(k);
//                 return null;
//             }
//         }
//         return null;
//     }

//     @Override
//     public V compute(K k, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         V newVal = remappingFunction.apply(k, get(k));
//         if (newVal == null) {
//             remove(k);
//             return null;
//         } else {
//             put(k, newVal);
//             return newVal;
//         }
//     }

//     @Override
//     public V merge(K k, V v, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         Objects.requireNonNull(v);
//         V oldValue = get(k);
//         V newValue = (oldValue == null) ? v : remappingFunction.apply(oldValue, v);
//         if (newValue == null) {
//             remove(k);
//         } else {
//             put(k, newValue);
//         }
//         return newValue;
//     }
}