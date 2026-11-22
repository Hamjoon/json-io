package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_putAll_Test {

    private JsonObject jsonObject;

    /**
     * Map whose {@code entrySet()} returns {@code null}.
     */
    private static class NullEntrySetMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return null;
        }

        // The remaining methods are irrelevant for this test and throw UnsupportedOperationException
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object put(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Object> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Object> values() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Map whose {@code entrySet()} contains a {@code null} entry.
     */
    private static class NullEntryInSetMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            Set<Entry<Object, Object>> set = new HashSet<>();
            // deliberately add a null element
            set.add(null);
            return set;
        }

        // other methods are not used
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object put(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Object> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Object> values() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Map whose {@code entrySet()} throws a RuntimeException when called.
     */
    private static class EntrySetThrowsMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            throw new UnsupportedOperationException("entrySet not supported");
        }

        // other methods are not used
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object put(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Object> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Object> values() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Map whose iterator throws an exception on the second call to {@code next()}.
     */
    private static class IteratorThrowsMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return new AbstractSet<Entry<Object, Object>>() {

                @Override
                public Iterator<Entry<Object, Object>> iterator() {
                    return new Iterator<Entry<Object, Object>>() {

                        private int count = 0;

                        @Override
                        public boolean hasNext() {
                            return true;
                        }

                        @Override
                        public Entry<Object, Object> next() {
                            if (count++ == 0) {
                                return new AbstractMap.SimpleEntry<>("k1", "v1");
                            }
                            throw new IllegalStateException("Iterator failure");
                        }
                    };
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }

        // other methods are not used
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object put(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Object> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Object> values() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Map that throws {@link ConcurrentModificationException} during iteration.
     */
    private static class ConcurrentModificationMap implements Map<Object, Object> {

        private final Map<Object, Object> delegate = new LinkedHashMap<>();

        ConcurrentModificationMap() {
            delegate.put("a", 1);
            delegate.put("b", 2);
        }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            // Return a view that modifies the underlying map while iterating
            return new AbstractSet<Entry<Object, Object>>() {

                @Override
                public Iterator<Entry<Object, Object>> iterator() {
                    Iterator<Entry<Object, Object>> it = delegate.entrySet().iterator();
                    return new Iterator<Entry<Object, Object>>() {

                        private boolean first = true;

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<Object, Object> next() {
                            if (first) {
                                // modify the map after the first element is retrieved
                                delegate.put("c", 3);
                                first = false;
                            }
                            // this will now detect concurrent modification
                            return it.next();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }

        // other methods delegate to the internal map (not needed for the test)
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public Object get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        @Override
        public Object remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<Object> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Object> values() {
            return delegate.values();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
        jsonObject = null;
    }

    private static Stream<Arguments> simpleMapsProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), 0, null, null), Arguments.of(Collections.singletonMap("name", "Alice"), 1, "name", "Alice"));
    }

    @Test
    void putAllAddsAllEntries() {
        // given
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(3, jsonObject.size(), "JsonObject should contain three entries");
        assertEquals(1, jsonObject.get("one"));
        assertEquals(2, jsonObject.get("two"));
        assertEquals(3, jsonObject.get("three"));
    }

    @Test
    void putAllOverridesExistingKeys() {
        // given
        jsonObject.put("alpha", "A");
        jsonObject.put("beta", "B");
        Map<String, String> source = new HashMap<>();
        // existing key, different value
        source.put("beta", "B-override");
        // new key
        source.put("gamma", "C");
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(3, jsonObject.size(), "JsonObject should contain three entries after override");
        assertEquals("A", jsonObject.get("alpha"));
        assertEquals("B-override", jsonObject.get("beta"), "Existing key should be overridden");
        assertEquals("C", jsonObject.get("gamma"));
    }

    @Test
    void putAllWithEmptyMapLeavesJsonObjectUnchanged() {
        // given
        jsonObject.put("key", "value");
        Map<String, String> empty = new HashMap<>();
        // when
        jsonObject.putAll(empty);
        // then
        assertEquals(1, jsonObject.size());
        assertEquals("value", jsonObject.get("key"));
    }

    @Test
    void putAllNullMapThrowsNullPointerException() {
        // given
        Map<?, ?> nullMap = null;
        // when / then
        assertThrows(NullPointerException.class, () -> jsonObject.putAll(nullMap));
    }

    @Test
    void testPutAllWithEmptyMapWhenJsonObjectIsInitiallyEmpty() {
        // given – jsonObject is freshly created (empty)
        Map<String, String> empty = Collections.emptyMap();
        // when
        jsonObject.putAll(empty);
        // then
        assertEquals(0, jsonObject.size(), "JsonObject should remain empty after putAll with empty map");
        assertTrue(jsonObject.keySet().isEmpty(), "No keys should be present");
    }

    @Test
    void testPutAllWithSingleEntry() {
        // given
        Map<String, String> source = new HashMap<>();
        source.put("name", "Alice");
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(1, jsonObject.size());
        assertEquals("Alice", jsonObject.get("name"));
    }

    @Test
    void testPutAllWithMultipleEntries() {
        // given – heterogeneous values
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("id", 123);
        source.put("active", true);
        source.put("score", 99.5);
        source.put("tags", Arrays.asList("java", "json"));
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(4, jsonObject.size());
        assertEquals(123, jsonObject.get("id"));
        assertEquals(true, jsonObject.get("active"));
        assertEquals(99.5, jsonObject.get("score"));
        assertEquals(Arrays.asList("java", "json"), jsonObject.get("tags"));
    }

    @Test
    void testPutAllOverwriteExistingSingleEntry() {
        // given
        jsonObject.put("key", "oldValue");
        Map<String, String> source = new HashMap<>();
        source.put("key", "newValue");
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(1, jsonObject.size(), "Size should stay 1 after overwriting");
        assertEquals("newValue", jsonObject.get("key"));
    }

    @Test
    void testPutAllWithNullKeyAndNullValue() {
        // given
        Map<Object, Object> source = new HashMap<>();
        source.put(null, null);
        source.put("realKey", "value");
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(2, jsonObject.size());
        assertTrue(jsonObject.keySet().contains(null), "JsonObject should contain a null key");
        assertNull(jsonObject.get(null), "Value for null key should be null");
        assertEquals("value", jsonObject.get("realKey"));
    }

    @Test
    void testPutAllWithNullValue() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put("someKey", null);
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(1, jsonObject.size());
        assertTrue(jsonObject.containsKey("someKey"));
        assertNull(jsonObject.get("someKey"));
    }

    @Test
    void testPutAllWithUnmodifiableMap() {
        // given
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        mutable.put("b", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(mutable);
        // when
        jsonObject.putAll(unmodifiable);
        // then
        assertEquals(2, jsonObject.size());
        assertEquals(1, jsonObject.get("a"));
        assertEquals(2, jsonObject.get("b"));
    }

    @Test
    void testPutAllWithNestedJsonObject() {
        // given – inner JsonObject with two entries
        JsonObject inner = new JsonObject();
        inner.put("x", 10);
        inner.put("y", 20);
        Map<String, Object> source = new HashMap<>();
        source.put("inner", inner);
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(1, jsonObject.size());
        Object retrieved = jsonObject.get("inner");
        assertTrue(retrieved instanceof JsonObject, "Value should be a JsonObject");
        JsonObject retrievedInner = (JsonObject) retrieved;
        assertEquals(10, retrievedInner.get("x"));
        assertEquals(20, retrievedInner.get("y"));
    }

    @Test
    void testPutAllWithNullEntrySet() {
        // given
        Map<Object, Object> badMap = new NullEntrySetMap();
        // when / then
        assertThrows(NullPointerException.class, () -> jsonObject.putAll(badMap));
    }

    @Test
    void testPutAllWithNullEntryInSet() {
        // given
        Map<Object, Object> badMap = new NullEntryInSetMap();
        // when / then
        assertThrows(NullPointerException.class, () -> jsonObject.putAll(badMap));
    }

    @Test
    void testPutAllEntrySetThrowsException() {
        // given
        Map<Object, Object> badMap = new EntrySetThrowsMap();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> jsonObject.putAll(badMap));
    }

    @Test
    void testPutAllIteratorThrowsException() {
        // given
        Map<Object, Object> badMap = new IteratorThrowsMap();
        // when / then
        assertThrows(IllegalStateException.class, () -> jsonObject.putAll(badMap));
    }

    @Test
    void testPutAllConcurrentModification() {
        // given
        Map<Object, Object> badMap = new ConcurrentModificationMap();
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> jsonObject.putAll(badMap));
    }

    @ParameterizedTest(name = "[{index}] map size={1}")
    @MethodSource("simpleMapsProvider")
    void parameterizedPutAllTests(Map<String, Object> source, int expectedSize, String expectedKey, Object expectedValue) {
        // when
        jsonObject.putAll(source);
        // then
        assertEquals(expectedSize, jsonObject.size());
        if (expectedKey != null) {
            assertEquals(expectedValue, jsonObject.get(expectedKey));
        }
    }
}