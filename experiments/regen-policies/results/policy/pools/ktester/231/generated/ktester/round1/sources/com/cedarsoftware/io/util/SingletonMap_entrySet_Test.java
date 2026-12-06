package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_entrySet_Test implements Map<K, V> {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    /**
     * Sentinel indicating that the map is empty.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the key when the map is initialized; otherwise {@code UNINITIALIZED}.
     */
    private Object key = UNINITIALIZED;

    /**
     * Holds the value when the map is initialized; otherwise {@code null}.
     */
//     private V value;

    /**
     * Simple mutable entry that reflects changes back into the enclosing map.
     */
//     private class SimpleEntry implements Entry<K, V> {

//         @SuppressWarnings("unchecked")
//         @Override
//         public K getKey() {
//             return (K) key;
//         }

//         @Override
//         public V getValue() {
//             return value;
//         }

//         @Override
//         public V setValue(V newValue) {
//             V old = value;
//             value = newValue;
//             return old;
//         }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        singletonMap = new SingletonMap<>("k", "v");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        emptyMap = null;
        singletonMap = null;
    }

    /**
     * @return {@code true} if the map currently holds a key/value pair.
     */
    private boolean isInitialized() {
        return key != UNINITIALIZED;
    }

//     @Test
//     void entrySetIsEmptyWhenMapIsUninitialized() {
//         Set<Map.Entry<String, String>> entries = emptyMap.entrySet();
//         assertTrue(entries.isEmpty(), "entrySet should be empty for an uninitialized map");
//         assertEquals(0, entries.size(), "Size of entrySet should be 0 for an empty map");
//     }

//     @Test
//     void entrySetContainsSingleEntryWhenMapIsInitialized() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertFalse(entries.isEmpty(), "entrySet should not be empty for an initialized map");
//         assertEquals(1, entries.size(), "entrySet should contain exactly one element");
//         Map.Entry<String, String> entry = entries.iterator().next();
//         assertEquals("k", entry.getKey(), "Entry key should match the map key");
//         assertEquals("v", entry.getValue(), "Entry value should match the map value");
//     }

//     @Test
//     void entrySetEntrySetValueUpdatesUnderlyingMap() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Map.Entry<String, String> entry = entries.iterator().next();
//         // setValue should return the previous value
//         String old = entry.setValue("newV");
//         assertEquals("v", old, "setValue should return the previous value");
//         // The map must reflect the new value
//         assertEquals("newV", singletonMap.get("k"), "Map should reflect the updated value");
//         // The entry view should also reflect the new value
//         assertEquals("newV", entry.getValue(), "Entry view should reflect the updated value");
//     }

//     @Test
//     void entrySetIsUnmodifiable() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         // The set returned by Collections.singleton is immutable.
//         assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet should throw UnsupportedOperationException");
//     }

//     @Test
//     void entrySetAfterClearReturnsEmptyImmutableSet() {
//         // Ensure the map is initialized first
//         singletonMap.put("any", "value");
//         singletonMap.clear();
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertTrue(entries.isEmpty(), "entrySet should be empty after clear()");
//         assertEquals(0, entries.size(), "Size should be 0 after clear()");
//         // Immutability check
//         assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet after clear should throw UnsupportedOperationException");
//     }

//     @Test
//     void entrySetAfterRemoveReturnsEmptyImmutableSet() {
//         singletonMap.put("k", "v");
//         singletonMap.remove("k");
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertTrue(entries.isEmpty(), "entrySet should be empty after remove()");
//         assertEquals(0, entries.size(), "Size should be 0 after remove()");
//         assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet after remove should throw UnsupportedOperationException");
//     }

//     @Test
//     void entrySetAfterSecondPutReplacesPreviousKeyAndValue() {
//         // First put (already done by constructor)
//         // second put replaces internal key/value
//         singletonMap.put("newKey", "newValue");
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertEquals(1, entries.size(), "entrySet should still contain exactly one entry");
//         Map.Entry<String, String> entry = entries.iterator().next();
//         assertEquals("newKey", entry.getKey(), "Key should be replaced by the second put");
//         assertEquals("newValue", entry.getValue(), "Value should be replaced by the second put");
//     }

//     @Test
//     void entrySetAcceptsNullKeyAndNullValue() {
//         SingletonMap<String, String> mapWithNulls = new SingletonMap<>();
//         mapWithNulls.put(null, null);
//         Set<Map.Entry<String, String>> entries = mapWithNulls.entrySet();
//         assertEquals(1, entries.size(), "Singleton set should contain one entry for null key/value");
//         Map.Entry<String, String> entry = entries.iterator().next();
//         assertNull(entry.getKey(), "Entry key should be null");
//         assertNull(entry.getValue(), "Entry value should be null");
//     }

//     @Test
//     void iteratorRemoveThrowsUnsupportedOperationException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Iterator<Map.Entry<String, String>> it = entries.iterator();
//         assertTrue(it.hasNext(), "Iterator should have one element");
//         // consume the sole element
//         it.next();
//         assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for immutable set");
//     }

//     @Test
//     void entrySetContainsEqualEntry() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Map.Entry<String, String> equalEntry = new AbstractMap.SimpleEntry<>("k", "v");
//         assertTrue(entries.contains(equalEntry), "A newly created entry with same key/value should be reported as contained");
//     }

//     @Test
//     void entrySetToArrayContentMatchesStoredEntry() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Object[] array = entries.toArray();
//         assertEquals(1, array.length, "toArray() should return an array of length 1");
//         assertTrue(array[0] instanceof Map.Entry, "Array element should be a Map.Entry");
//         @SuppressWarnings("unchecked")
//         Map.Entry<String, String> entry = (Map.Entry<String, String>) array[0];
//         assertEquals("k", entry.getKey(), "Entry key from toArray should match");
//         assertEquals("v", entry.getValue(), "Entry value from toArray should match");
//     }

//     @Test
//     void entrySetHashCodeEqualsEntryHashCode() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Map.Entry<String, String> entry = entries.iterator().next();
//         assertEquals(entry.hashCode(), entries.hashCode(), "Hash code of singleton set should equal hash code of its sole entry");
//     }

//     @Test
//     void entrySetIsEmptyAfterPutReturnsFalse() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertFalse(entries.isEmpty(), "After a successful put, entrySet().isEmpty() must be false");
//     }

//     @Test
//     void iteratorNextAfterEndThrowsNoSuchElementException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         Iterator<Map.Entry<String, String>> it = entries.iterator();
//         // First call returns the entry
//         assertTrue(it.hasNext());
//         it.next();
//         // Second call should throw
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next, "Calling iterator.next() after the last element must throw NoSuchElementException");
//     }

//     @Test
//     void entrySetAddAllThrowsUnsupportedOperationException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("a", "b"));
//         assertThrows(UnsupportedOperationException.class, () -> entries.addAll(list), "addAll() must throw UnsupportedOperationException for immutable entrySet");
//     }

//     @Test
//     void entrySetRemoveAllThrowsUnsupportedOperationException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("k", "v"));
//         assertThrows(UnsupportedOperationException.class, () -> entries.removeAll(list), "removeAll() must throw UnsupportedOperationException for immutable entrySet");
//     }

//     @Test
//     void entrySetRetainAllThrowsUnsupportedOperationException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("k", "v"));
//         assertThrows(UnsupportedOperationException.class, () -> entries.retainAll(list), "retainAll() must throw UnsupportedOperationException for immutable entrySet");
//     }

//     @Test
//     void entrySetClearThrowsUnsupportedOperationException() {
//         Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
//         assertThrows(UnsupportedOperationException.class, entries::clear, "clear() must throw UnsupportedOperationException for immutable entrySet");
//     }

    @Override
    public int size() {
        return isInitialized() ? 1 : 0;
    }

    @Override
    public boolean isEmpty() {
        return !isInitialized();
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public boolean containsKey(Object k) {
//         if (!isInitialized())
//             return false;
//         return Objects.equals((K) key, k);
//     }

    @Override
    public boolean containsValue(Object v) {
        if (!isInitialized())
            return false;
        return Objects.equals(value, v);
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object k) {
//         if (containsKey(k))
//             return value;
//         return null;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K k, V v) {
//         if (!isInitialized()) {
//             key = k;
//             value = v;
//             return null;
//         } else {
//             // replace the existing entry – return the old value
//             V old = value;
//             key = k;
//             value = v;
//             return old;
//         }
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object k) {
//         if (!isInitialized())
//             return null;
//         if (Objects.equals((K) key, k)) {
//             V old = value;
//             key = UNINITIALIZED;
//             value = null;
//             return old;
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         // The contract of SingletonMap permits at most one entry.
//         // If the supplied map contains more than one entry we throw.
//         if (m == null)
//             throw new NullPointerException();
//         if (m.size() > 1)
//             throw new UnsupportedOperationException("Cannot add more than one item to a SingletonMap");
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        key = UNINITIALIZED;
        value = null;
    }

//     @Override
//     public Set<K> keySet() {
//         if (!isInitialized())
//             return Set.of();
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return Set.of(k);
//     }

//     @Override
//     public Collection<V> values() {
//         if (!isInitialized())
//             return Set.of();
//         return Set.of(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public int size() {
//                 return isInitialized() ? 1 : 0;
//             }
// 
//             @Override
//             public boolean isEmpty() {
//                 return !isInitialized();
//             }
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 return new Iterator<>() {
// 
//                     private boolean hasNext = isInitialized();
// 
//                     @Override
//                     public boolean hasNext() {
//                         return hasNext;
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         if (!hasNext)
//                             throw new NoSuchElementException();
//                         hasNext = false;
//                         return new SimpleEntry();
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
//             public boolean contains(Object o) {
//                 if (!isInitialized())
//                     return false;
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 @SuppressWarnings("unchecked")
//                 Entry<K, V> e = (Entry<K, V>) o;
//                 return Objects.equals(e.getKey(), getKey()) && Objects.equals(e.getValue(), getValue());
//             }
// 
//             @Override
//             public boolean add(Entry<K, V> kvEntry) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public boolean addAll(Collection<? extends Entry<K, V>> c) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public boolean retainAll(Collection<?> c) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public boolean removeAll(Collection<?> c) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void clear() {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public int hashCode() {
//                 return isInitialized() ? new SimpleEntry().hashCode() : 0;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 if (this == o)
//                     return true;
//                 if (!(o instanceof Set))
//                     return false;
//                 Set<?> other = (Set<?>) o;
//                 if (size() != other.size())
//                     return false;
//                 return other.containsAll(this);
//             }
// 
//             /**
//              * Helper to fetch the current key when the map is initialized.
//              */
//             @SuppressWarnings("unchecked")
//             private K getKey() {
//                 return (K) key;
//             }
// 
//             /**
//              * Helper to fetch the current value when the map is initialized.
//              */
//             private V getValue() {
//                 return value;
//             }
//         };
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        if (size() != m.size())
            return false;
        if (isEmpty())
            return true;
        Entry<K, V> e = entrySet().iterator().next();
        return Objects.equals(m.get(e.getKey()), e.getValue());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        if (!isInitialized())
            return "{}";
        return "{" + entrySet().iterator().next() + '}';
    }
}