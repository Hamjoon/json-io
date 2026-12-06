package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
// class JsonObject_entrySet_Test implements Map<Object, Object> {

    private JsonObject jsonObject;

    /**
     * Cached hash code – cleared whenever the content changes.
     */
    Integer hash;

    /**
     * Parallel arrays used when the JSON representation stores keys / values
     *  separately (the “@keys” / “@items” feature of the original library).
     */
    Object[] keys;

    Object[] items;

    /**
     * Fallback map used when the object does not have the parallel arrays.
     */
//     final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * Entry implementation that delegates to the parallel arrays.
     */
//     private class Entry implements Map.Entry<Object, Object> {

        // index into {@code keys} / {@code items}
        private final int index;

        Entry(int index) {
            this.index = index;
        }

//         @Override
//         public Object getKey() {
//             return keys[index];
//         }

//         @Override
//         public Object getValue() {
//             // May throw ArrayIndexOutOfBoundsException if the items array is
//             // shorter than the keys array – this is the behaviour the tests
//             // expect.
//             return items[index];
//         }

//         @Override
//         public Object setValue(Object value) {
//             // Same OOB behaviour as getValue – the exception propagates.
//             Object old = items[index];
//             items[index] = value;
//             // Invalidate the cached hash of the enclosing JsonObject.
//             JsonObject.this.hash = null;
//             return old;
//         }

//         @Override
//         public int hashCode() {
//             // Must call key/value hashCode() directly so that any exception
//             // bubbles up to the caller.
//             return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
//         }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Map.Entry))
//                 return false;
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             // Propagate possible exceptions from key.equals / value.equals.
//             return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
//         }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

//     @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /* ---------- simple mutators for the test harness ---------- */
    public void setKeys(Object[] keys) {
        this.keys = keys;
        // Invalidate the cached hash – the content has effectively changed.
        this.hash = null;
    }

    public void setItems(Object[] items) {
        this.items = items;
        this.hash = null;
    }

    /**
     * Moves the content of the parallel arrays into {@code jsonStore}.
     */
    private void migrateToMap() {
        if (keys == null)
            return;
        for (int i = 0; i < keys.length; i++) {
            jsonStore.put(keys[i], items[i]);
        }
        keys = null;
        items = null;
        hash = null;
    }

    /**
     * When {@code keys} and {@code items} are set, {@code entrySet()} must build
     * a set of {@link Map.Entry} objects that delegate to those arrays.
     */
//     @Test
//     void entrySet_usesKeysAndItemsArrays() {
//         // Arrange
//         Object[] keys = new Object[] { "first", "second", "third" };
//         Object[] items = new Object[] { 10, 20, 30 };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         // Act
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         // Assert size
//         assertEquals(3, entrySet.size(), "Entry set size should match number of keys");
//         // Verify each entry reflects the underlying arrays
//         Map<Object, Object> asMap = new HashMap<>();
//         for (Map.Entry<Object, Object> e : entrySet) {
//             asMap.put(e.getKey(), e.getValue());
//         }
//         assertEquals(10, asMap.get("first"));
//         assertEquals(20, asMap.get("second"));
//         assertEquals(30, asMap.get("third"));
//         // Modify a value through the entry and ensure the underlying array changes
//         Map.Entry<Object, Object> firstEntry = entrySet.stream().filter(e -> "first".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'first'"));
//         Object old = firstEntry.setValue(99);
//         assertEquals(10, old, "setValue should return the previous value");
//         assertEquals(99, items[0], "Underlying items array must be updated");
//         // The entry set should now reflect the new value
//         assertEquals(99, jsonObject.entrySet().stream().filter(e -> "first".equals(e.getKey())).findFirst().get().getValue());
//     }

    /**
     * When no {@code keys} / {@code items} arrays are present, the method must
     * delegate to the internal {@code jsonStore} map.
     */
//     @Test
//     void entrySet_usesJsonStoreWhenNoArrays() {
//         // Arrange – populate the map via the public API
//         jsonObject.put("alpha", "A");
//         jsonObject.put("beta", "B");
//         // Act
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         // Assert that the set contains the expected entries
//         assertEquals(2, entrySet.size(), "Entry set size should match number of map entries");
//         Map<Object, Object> asMap = new HashMap<>();
//         for (Map.Entry<Object, Object> e : entrySet) {
//             asMap.put(e.getKey(), e.getValue());
//         }
//         assertEquals("A", asMap.get("alpha"));
//         assertEquals("B", asMap.get("beta"));
//         // Modify a value through an entry and verify the change is reflected in the JsonObject
//         Map.Entry<Object, Object> betaEntry = entrySet.stream().filter(e -> "beta".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'beta'"));
//         betaEntry.setValue("B-modified");
//         assertEquals("B-modified", jsonObject.get("beta"));
//     }

    /**
     * Verify that {@code equals} and {@code hashCode} of the generated entries
     * behave like standard map entries.
     */
//     @Test
//     void entrySet_generatedEntryEqualsAndHashCode() {
//         // Arrange
//         Object[] keys = new Object[] { "k1" };
//         Object[] items = new Object[] { "v1" };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         // Act
//         Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
//         // Assert equality with a regular map entry having same key/value
//         Map.Entry<Object, Object> reference = Map.entry("k1", "v1");
//         assertTrue(entry.equals(reference), "Generated entry should be equal to a standard entry with same key/value");
//         assertEquals(entry.hashCode(), reference.hashCode(), "Hash codes should be identical");
//     }

    /**
     * keysAndItemsPresent – case: two elements, verify size and contents.
     */
//     @Test
//     void keysAndItemsPresent_twoElements() {
//         // Arrange
//         Object[] keys = new Object[] { "a", "b" };
//         Object[] items = new Object[] { 1, 2 };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         // Act
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         // Assert
//         assertEquals(2, entrySet.size(), "Entry set should contain two entries");
//         Map<Object, Object> map = new HashMap<>();
//         entrySet.forEach(e -> map.put(e.getKey(), e.getValue()));
//         assertEquals(1, map.get("a"));
//         assertEquals(2, map.get("b"));
//     }

    /**
     * keysAndItemsPresent – after setValue the underlying array is updated
     * and the cached hash becomes {@code null}.
     */
//     @Test
//     void keysAndItemsPresent_setValueResetsHash() throws Exception {
//         // Arrange
//         Object[] keys = new Object[] { "a", "b" };
//         Object[] items = new Object[] { 1, 2 };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         // Force a hash to be cached (by calling hashCode once)
//         jsonObject.hashCode();
//         // Act
//         Map.Entry<Object, Object> first = jsonObject.entrySet().stream().filter(e -> "a".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'a'"));
//         Object old = first.setValue(99);
//         assertEquals(1, old, "setValue must return the previous value");
//         // Assert that the underlying array changed
//         assertEquals(99, items[0], "Underlying items array must reflect new value");
//         // Verify that the cached hash field was cleared
//         Field hashField = JsonObject.class.getDeclaredField("hash");
//         hashField.setAccessible(true);
//         assertNull(hashField.get(jsonObject), "hash field should be null after setValue");
//     }

    /**
     * keysAndItemsPresent – empty arrays should produce an empty set.
     */
//     @Test
//     void keysAndItemsPresent_emptyArrays() {
//         jsonObject.setKeys(new Object[0]);
//         jsonObject.setItems(new Object[0]);
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         assertTrue(entrySet.isEmpty(), "Entry set must be empty when keys/items are empty arrays");
//     }

    /**
     * jsonStoreFallback – empty jsonStore returns an empty set.
     */
//     @Test
//     void jsonStoreFallback_emptyStore() {
//         // No entries added, keys/items remain null
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         assertTrue(entrySet.isEmpty(), "Entry set should be empty when jsonStore is empty");
//     }

    /**
     * jsonStoreFallback – two entries added via {@code put} preserve insertion order.
     */
//     @Test
//     void jsonStoreFallback_twoEntriesPreserveOrder() {
//         jsonObject.put("x", 10);
//         jsonObject.put("y", 20);
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         assertEquals(2, entrySet.size(), "Entry set size must be 2");
//         Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
//         Map.Entry<Object, Object> first = it.next();
//         assertEquals("x", first.getKey());
//         assertEquals(10, first.getValue());
//         Map.Entry<Object, Object> second = it.next();
//         assertEquals("y", second.getKey());
//         assertEquals(20, second.getValue());
//     }

    /**
     * mismatchedArrayLengths – keys longer than items causes {@code ArrayIndexOutOfBoundsException}
     * when accessing the second entry's value.
     */
//     @Test
//     void mismatchedArrayLengths_getValueThrows() {
//         jsonObject.setKeys(new Object[] { "a", "b" });
//         // shorter
//         jsonObject.setItems(new Object[] { 1 });
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         assertEquals(2, entrySet.size(), "Entry set should be built from keys length");
//         // Get the second entry (index 1)
//         List<Map.Entry<Object, Object>> list = new ArrayList<>(entrySet);
//         Map.Entry<Object, Object> second = list.get(1);
//         assertThrows(ArrayIndexOutOfBoundsException.class, second::getValue, "Accessing getValue on mismatched array should throw");
//     }

    /**
     * mismatchedArrayLengths – setValue on the second entry throws {@code ArrayIndexOutOfBoundsException}.
     */
//     @Test
//     void mismatchedArrayLengths_setValueThrows() {
//         jsonObject.setKeys(new Object[] { "a", "b" });
//         // shorter
//         jsonObject.setItems(new Object[] { 1 });
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         List<Map.Entry<Object, Object>> list = new ArrayList<>(entrySet);
//         Map.Entry<Object, Object> second = list.get(1);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> second.setValue(99), "setValue on mismatched array should throw");
//     }

    /**
     * keyHashCodeThrows – a key whose {@code hashCode()} throws propagates the exception.
     */
//     @Test
//     void keyHashCodeThrows_propagatesException() {
//         // key whose hashCode throws
//         Object badKey = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("bad key hash");
//             }
// 
//             @Override
//             public boolean equals(Object obj) {
//                 return true;
//             }
//         };
//         jsonObject.setKeys(new Object[] { badKey });
//         jsonObject.setItems(new Object[] { "value" });
//         Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
//         RuntimeException ex = assertThrows(RuntimeException.class, entry::hashCode, "Calling hashCode on entry should propagate key.hashCode() exception");
//         assertEquals("bad key hash", ex.getMessage());
//     }

    /**
     * valueHashCodeThrows – a value whose {@code hashCode()} throws propagates the exception.
     */
//     @Test
//     void valueHashCodeThrows_propagatesException() {
//         // value whose hashCode throws
//         Object badValue = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("bad value hash");
//             }
// 
//             @Override
//             public boolean equals(Object obj) {
//                 return true;
//             }
//         };
//         jsonObject.setKeys(new Object[] { "k" });
//         jsonObject.setItems(new Object[] { badValue });
//         Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
//         RuntimeException ex = assertThrows(RuntimeException.class, entry::hashCode, "Calling hashCode on entry should propagate value.hashCode() exception");
//         assertEquals("bad value hash", ex.getMessage());
//     }

    /**
     * entryEqualsThrows – a key whose {@code equals()} throws causes {@code entry.equals(...)} to throw.
     */
//     @Test
//     void entryEqualsThrows_propagatesException() {
//         // key whose equals throws
//         Object badKey = new Object() {
// 
//             @Override
//             public boolean equals(Object obj) {
//                 throw new RuntimeException("bad key equals");
//             }
// 
//             @Override
//             public int hashCode() {
//                 return 1;
//             }
//         };
//         jsonObject.setKeys(new Object[] { badKey });
//         jsonObject.setItems(new Object[] { "v" });
//         Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
//         Map.Entry<Object, Object> other = new AbstractMap.SimpleEntry<>(badKey, "v");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> entry.equals(other), "entry.equals should propagate key.equals() exception");
//         assertEquals("bad key equals", ex.getMessage());
//     }

//     @Override
//     public int size() {
//         if (keys != null)
//             return keys.length;
//         return jsonStore.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         if (keys != null) {
//             for (Object k : keys) if (Objects.equals(k, key))
//                 return true;
//             return false;
//         }
//         return jsonStore.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         if (items != null) {
//             for (Object v : items) if (Objects.equals(v, value))
//                 return true;
//             return false;
//         }
//         return jsonStore.containsValue(value);
//     }

    @Override
    public Object get(Object key) {
        if (keys != null) {
            for (int i = 0; i < keys.length; i++) if (Objects.equals(keys[i], key))
                return items[i];
            return null;
        }
        return jsonStore.get(key);
    }

    @Override
    public Object put(Object key, Object value) {
        // When we have parallel arrays we must fall back to the map – the
        // original library does the same when a mutation occurs.
        if (keys != null) {
            // Force migration to the map representation.
            migrateToMap();
        }
        Object old = jsonStore.put(key, value);
        // content changed – clear cached hash
        hash = null;
        return old;
    }

    @Override
    public Object remove(Object key) {
        if (keys != null)
            // same reasoning as in {@code put}
            migrateToMap();
        Object old = jsonStore.remove(key);
        hash = null;
        return old;
    }

//     @Override
//     public void putAll(Map<?, ?> m) {
//         for (Map.Entry<?, ?> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

    @Override
    public void clear() {
        if (keys != null) {
            keys = null;
            items = null;
        }
        jsonStore.clear();
        hash = null;
    }

//     @Override
//     public Set<Object> keySet() {
//         return entrySet().stream().map(Map.Entry::getKey).collect(java.util.stream.Collectors.toCollection(LinkedHashMap::new)).keySet();
//     }

    @Override
    public java.util.Collection<Object> values() {
        return entrySet().stream().map(Map.Entry::getValue).collect(java.util.stream.Collectors.toList());
    }

//     @Override
//     public Set<Map.Entry<Object, Object>> entrySet() {
//         // If the parallel arrays are present we must expose them via a
//         // custom Set that does *not* eagerly compute hash codes (otherwise
//         // mismatched array lengths would cause an exception during Set
//         // construction).  When the arrays are absent we simply delegate to
//         // the underlying map.
//         if (keys == null)
//             return Collections.unmodifiableSet(jsonStore.entrySet());
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Map.Entry<Object, Object>> iterator() {
//                 return new Iterator<>() {
// 
//                     int index = 0;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return index < keys.length;
//                     }
// 
//                     @Override
//                     public Map.Entry<Object, Object> next() {
//                         if (!hasNext())
//                             throw new java.util.NoSuchElementException();
//                         final int i = index++;
//                         return new Entry(i);
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throw new UnsupportedOperationException();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return keys.length;
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 Object v = JsonObject.this.get(e.getKey());
//                 return Objects.equals(v, e.getValue());
//             }
//         };
//     }

    @Override
    public int hashCode() {
        // Cache the hash code – the original library does this.
        if (hash != null)
            return hash;
        int h = 0;
        if (keys != null) {
            for (int i = 0; i < keys.length; i++) {
                // The following line *must* call Objects.hashCode on the key
                // and value so that any exception thrown by those methods
                // propagates to the caller (required by the tests).
                h += Objects.hashCode(keys[i]) ^ Objects.hashCode(items[i]);
            }
        } else {
            h = jsonStore.hashCode();
        }
        hash = h;
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        return entrySet().equals(m.entrySet());
    }
}