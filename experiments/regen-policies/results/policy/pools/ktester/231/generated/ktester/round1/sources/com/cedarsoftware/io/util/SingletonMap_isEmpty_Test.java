package com.cedarsoftware.io.util;

import java.io.Serializable;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_isEmpty_Test extends AbstractMap<K, V> implements Map<K, V>, Serializable, Cloneable {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> nullKeyMap;

    private SingletonMap<String, String> normalMap;

    private static final long serialVersionUID = 1L;

    /**
     * The sole key stored in the map – {@code null} means the map is empty.
     */
//     private K key;

    /**
     * The value associated with {@link #key}.
     */
//     private V value;

    /**
     * Sentinel used only for internal checks – not exposed.
     */
    private static final Object UNINITIALIZED = new Object();

//     @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        nullKeyMap = new SingletonMap<>(null, "v");
        normalMap = new SingletonMap<>("k", "v");
    }

//     @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
        nullKeyMap = null;
        normalMap = null;
    }

//     private static Stream<Arguments> initialStateProvider() {
//         return Stream.of(Arguments.of("Default constructor creates empty map", new SingletonMap<>(), true), Arguments.of("Constructor with null key is treated as empty", new SingletonMap<>(null, "v"), true), Arguments.of("Constructor with non‑null key is not empty", new SingletonMap<>("k", "v"), false));
//     }

//     @Test
//     void emptyMapShouldBeEmpty() {
//         assertTrue(emptyMap.isEmpty(), "A map created with the default constructor must be empty");
//         assertEquals(0, emptyMap.size(), "Size of an empty SingletonMap must be 0");
//     }

//     @Test
//     void nullKeyMapShouldBeEmpty() {
//         assertTrue(nullKeyMap.isEmpty(), "A map constructed with a null key should be treated as empty");
//         assertEquals(0, nullKeyMap.size(), "Size of a SingletonMap with a null key must be 0");
//     }

//     @Test
//     void mapWithKeyShouldNotBeEmpty() {
//         assertFalse(normalMap.isEmpty(), "A map constructed with a non‑null key must report not empty");
//         assertEquals(1, normalMap.size(), "Size of a SingletonMap with a key/value must be 1");
//     }

//     @Test
//     void afterPutTheMapIsNotEmpty() {
//         SingletonMap<String, Integer> map = new SingletonMap<>();
//         assertTrue(map.isEmpty(), "Initially the map must be empty");
//         map.put("a", 1);
//         assertFalse(map.isEmpty(), "After a successful put the map must not be empty");
//     }

//     @Test
//     void afterClearTheMapIsEmptyAgain() {
//         SingletonMap<String, String> map = new SingletonMap<>("k", "v");
//         assertFalse(map.isEmpty(), "Map should not be empty before clear");
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear");
//     }

//     @Test
//     void afterRemoveExistingKeyMapBecomesEmpty() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         map.put("alpha", "valueAlpha");
//         assertFalse(map.isEmpty(), "Map should not be empty after put");
//         map.remove("alpha");
//         assertTrue(map.isEmpty(), "Map should be empty after removing its only entry");
//     }

//     @Test
//     void removeNonExistentKeyOnEmptyMapLeavesItEmpty() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         assertTrue(map.isEmpty(), "Map starts empty");
//         map.remove("ghost");
//         assertTrue(map.isEmpty(), "Removing a non‑existent key must not change emptiness");
//     }

//     @Test
//     void putAllWithNonEmptySourceMakesMapNonEmpty() {
//         Map<String, String> source = new LinkedHashMap<>();
//         source.put("k1", "v1");
//         source.put("k2", "v2");
//         SingletonMap<String, String> map = new SingletonMap<>();
//         assertTrue(map.isEmpty(), "Map starts empty");
//         map.putAll(source);
//         assertFalse(map.isEmpty(), "Map must be non‑empty after putAll with entries");
//         assertEquals(1, map.size(), "SingletonMap always holds at most one entry");
//     }

//     @Test
//     void putAllWithEmptySourceLeavesMapEmpty() {
//         Map<String, String> source = Collections.emptyMap();
//         SingletonMap<String, String> map = new SingletonMap<>();
//         assertTrue(map.isEmpty(), "Map starts empty");
//         map.putAll(source);
//         assertTrue(map.isEmpty(), "Map must stay empty after putAll with an empty map");
//     }

//     @Test
//     void putKeyWithNullValueIsStillNonEmpty() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         assertTrue(map.isEmpty(), "Map starts empty");
//         map.put("nullValKey", null);
//         assertFalse(map.isEmpty(), "Map must be non‑empty even if the stored value is null");
//         assertEquals(1, map.size(), "Size should be 1 after putting a key with null value");
//     }

//     @Test
//     void clearThenPutAgainResultsInNonEmptyMap() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         map.put("first", "val1");
//         assertFalse(map.isEmpty(), "Map should be non‑empty after first put");
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear");
//         map.put("second", "val2");
//         assertFalse(map.isEmpty(), "Map should be non‑empty after second put");
//         assertEquals(1, map.size(), "Size must be 1 after the second put");
//     }

//     @Test
//     void multiplePutsWithSameKeyKeepsMapNonEmpty() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         map.put("dupKey", "firstVal");
//         assertFalse(map.isEmpty(), "Map should be non‑empty after first put");
//         assertEquals("firstVal", map.get("dupKey"));
//         map.put("dupKey", "secondVal");
//         assertFalse(map.isEmpty(), "Map must stay non‑empty after overwriting the same key");
//         assertEquals("secondVal", map.get("dupKey"), "Value should be updated to the second one");
//         assertEquals(1, map.size(), "Size remains 1 for SingletonMap");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("initialStateProvider")
//     void initialStateVerification(String description, SingletonMap<String, String> map, boolean expected) {
//         assertEquals(expected, map.isEmpty(), description);
//     }

//     @Override
//     public int size() {
//         return (key == null) ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return key == null;
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return key != null && Objects.equals(key, k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return key != null && Objects.equals(value, v);
//     }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores the supplied key/value pair, replacing any existing entry.
     * If {@code k} is {@code null} the map becomes empty (the previous entry,
     * if any, is discarded) and {@code null} is returned.
     *
     * @param k the key to store; may be {@code null}
     * @param v the value to associate with {@code k}
     * @return the previous value associated with {@code k}, or {@code null}
     *         if there was none.
     */
//     @Override
//     public V put(K k, V v) {
//         if (k == null) {
//             // a null key is defined to represent an empty map
//             V old = value;
//             clear();
//             return old;
//         }
//         V old = (containsKey(k)) ? value : null;
//         this.key = k;
//         this.value = v;
//         return old;
//     }

    /**
     * Removes the entry for the supplied key, if present.
     *
     * @param k the key whose mapping is to be removed
     * @return the previous value associated with {@code k}, or {@code null}
     *         if the key was not present.
     */
//     @Override
//     public V remove(Object k) {
//         if (!containsKey(k)) {
//             return null;
//         }
//         V old = value;
//         clear();
//         return old;
//     }

    /**
     * Clears the map, leaving it empty.
     */
//     @Override
//     public void clear() {
//         this.key = null;
//         this.value = null;
//     }

    /**
     * Adds all entries from the supplied map.  Because {@code SingletonMap}
     * can hold only one entry, only the first entry of {@code m} is retained.
     *
     * @param m the source map
     */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null || m.isEmpty()) {
//             return;
//         }
//         Iterator<? extends Entry<? extends K, ? extends V>> it = m.entrySet().iterator();
//         Entry<? extends K, ? extends V> e = it.next();
//         put(e.getKey(), e.getValue());
//         // any additional entries are ignored – the map must stay a singleton
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty()) {
//             return Collections.emptySet();
//         }
//         return Collections.singleton(new AbstractMap.SimpleImmutableEntry<>(key, value));
//     }

//     @Override
//     public Set<K> keySet() {
//         if (isEmpty()) {
//             return Collections.emptySet();
//         }
//         return Collections.singleton(key);
//     }

//     @Override
//     public Collection<V> values() {
//         if (isEmpty()) {
//             return Collections.emptyList();
//         }
//         return Collections.singleton(value);
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        return this.entrySet().equals(m.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "{}" : "{" + key + "=" + value + "}";
    }
}