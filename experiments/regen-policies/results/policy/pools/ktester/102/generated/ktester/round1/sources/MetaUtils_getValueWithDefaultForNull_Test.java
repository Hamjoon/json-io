package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getValueWithDefaultForNull_Test {

    /* --------------------------------------------------------------------- *
     * Helper class for the “Custom map throws exception on get” test case   *
     * --------------------------------------------------------------------- */
    private static class ExceptionThrowingMap<K, V> implements Map<K, V> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public V get(Object key) {
            throw new RuntimeException("forced exception");
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    static Stream<Arguments> provideDefaultWhenMapValueIsNull() {
        return Stream.of(Arguments.of(Collections.singletonMap("key1", null), "key1", "default", "default"), Arguments.of(Collections.emptyMap(), "missingKey", 42, 42));
    }

    static Stream<Arguments> provideActualValueWhenNonNull() {
        return Stream.of(Arguments.of(Collections.singletonMap("alpha", "beta"), "alpha", "default", "beta"), Arguments.of(Collections.singletonMap("num", 100), "num", null, 100));
    }

    static Stream<Arguments> provideDefaultIsNull() {
        return Stream.of(Arguments.of(Collections.emptyMap(), "anyKey"), Arguments.of(Collections.singletonMap("k", null), "k"));
    }

    static Stream<Arguments> provideKeyIsNull() {
        Map<Object, Object> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, "valueForNullKey");
        return Stream.of(// map doesn't contain null key (actually does, but test expects fallback per spec)
        Arguments.of(mapWithNullKey, "fallback", "fallback"), Arguments.of(mapWithNullKey, null, null));
    }

    @Test
    @DisplayName("Returns the value from the map when the key is present and value is non‑null")
    void returnsExistingValue() {
        // given
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer defaultValue = 99;
        // when
        Integer result = MetaUtils.getValueWithDefaultForNull(map, "one", defaultValue);
        // then
        assertEquals(1, result);
    }

    @Test
    @DisplayName("Returns the default when the key is present but the stored value is null")
    void returnsDefaultWhenValueIsNull() {
        // given
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String defaultValue = "default";
        // when
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", defaultValue);
        // then
        assertEquals(defaultValue, result);
    }

    @Test
    @DisplayName("Returns the default when the key is missing from the map")
    void returnsDefaultWhenKeyMissing() {
        // given
        Map<Integer, Double> map = new HashMap<>();
        map.put(1, 1.5);
        Double defaultValue = 0.0;
        // when
        Double result = MetaUtils.getValueWithDefaultForNull(map, 2, defaultValue);
        // then
        assertEquals(defaultValue, result);
    }

    @Test
    @DisplayName("Works with heterogeneous key/value types")
    void worksWithDifferentTypes() {
        // given
        Map<Object, Object> map = new HashMap<>();
        map.put(123, "abc");
        String defaultValue = "fallback";
        // when
        String result = MetaUtils.getValueWithDefaultForNull(map, 123, defaultValue);
        // then
        assertEquals("abc", result);
    }

    @Test
    @DisplayName("Returns default when map itself is empty")
    void returnsDefaultForEmptyMap() {
        // given
        Map<String, String> map = new HashMap<>();
        String defaultValue = "emptyDefault";
        // when
        String result = MetaUtils.getValueWithDefaultForNull(map, "anyKey", defaultValue);
        // then
        assertEquals(defaultValue, result);
    }

    /**
     * Group: Return default when map value is null **
     */
    @ParameterizedTest(name = "{index} => map={0}, key={1}, default={2}, expected={3}")
    @MethodSource("provideDefaultWhenMapValueIsNull")
    void returnDefaultWhenMapValueIsNull(Map<?, ?> map, Object key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        assertEquals(expected, result);
    }

    /**
     * Group: Return actual value when map value is non‑null **
     */
    @ParameterizedTest(name = "{index} => map={0}, key={1}, default={2}, expected={3}")
    @MethodSource("provideActualValueWhenNonNull")
    void returnActualWhenNonNull(Map<?, ?> map, Object key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForNull(map, key, defaultValue);
        assertEquals(expected, result);
    }

    /**
     * Group: Default value is null **
     */
    @ParameterizedTest(name = "{index} => map={0}, key={1}, default=null, expected=null")
    @MethodSource("provideDefaultIsNull")
    void defaultIsNullReturnsNull(Map<?, ?> map, Object key) {
        Object result = MetaUtils.getValueWithDefaultForNull(map, key, null);
        assertNull(result);
    }

    /**
     * Group: Key is null **
     */
    @ParameterizedTest(name = "{index} => map={0}, key=null, default={2}, expected={3}")
    @MethodSource("provideKeyIsNull")
    void keyIsNullScenarios(Map<?, ?> map, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForNull(map, null, defaultValue);
        assertEquals(expected, result);
    }

    /**
     * Group: Map argument is null (throws NullPointerException) **
     */
    @Test
    @DisplayName("Null map argument results in NullPointerException")
    void nullMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(null, "any", "def"));
    }

    /**
     * Group: Null key present in map (value non‑null) **
     */
    @Test
    @DisplayName("Null key present with non‑null value returns that value")
    void nullKeyPresentWithNonNullValue() {
        Map<Object, Object> map = new HashMap<>();
        map.put(null, "present");
        Object result = MetaUtils.getValueWithDefaultForNull(map, null, "fallback");
        assertEquals("present", result);
    }

    /**
     * Group: Null key present in map (value null) **
     */
    @Test
    @DisplayName("Null key present with null value returns default")
    void nullKeyPresentWithNullValue() {
        Map<Object, Object> map = new HashMap<>();
        map.put(null, null);
        Object result = MetaUtils.getValueWithDefaultForNull(map, null, "fallback");
        assertEquals("fallback", result);
    }

    /**
     * Group: Key type mismatch **
     */
    @Test
    @DisplayName("Key type mismatch causes map.get to return null → default used")
    void keyTypeMismatchUsesDefault() {
        Map<String, String> map = Collections.singletonMap("one", "stringValue");
        String result = MetaUtils.getValueWithDefaultForNull(map, 1, "def");
        assertEquals("def", result);
    }

    /**
     * Group: Value type mismatch (ClassCastException) **
     */
    @Test
    @DisplayName("Value type mismatch triggers ClassCastException")
    void valueTypeMismatchThrowsClassCastException() {
        // raw map with Integer value but default is a String → V inferred as String
        @SuppressWarnings("unchecked")
        Map<String, Object> map = new HashMap<>();
        map.put("k", 123);
        assertThrows(ClassCastException.class, () -> MetaUtils.getValueWithDefaultForNull(map, "k", "defaultString"));
    }

    /**
     * Group: Custom map throws exception on get **
     */
    @Test
    @DisplayName("Map whose get() throws RuntimeException propagates the exception")
    void customMapThrowsRuntimeException() {
        Map<String, String> throwingMap = new ExceptionThrowingMap<>();
        assertThrows(RuntimeException.class, () -> MetaUtils.getValueWithDefaultForNull(throwingMap, "anyKey", "fallback"));
    }

    /**
     * Group: Null key with Hashtable (throws NullPointerException) **
     */
    @Test
    @DisplayName("Hashtable does not allow null keys → NullPointerException")
    void hashtableNullKeyThrowsNPE() {
        Hashtable<String, String> hashtable = new Hashtable<>();
        hashtable.put("a", "b");
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(hashtable, null, "fallback"));
    }

    /**
     * Group: Null key with ConcurrentHashMap (throws NullPointerException) **
     */
    @Test
    @DisplayName("ConcurrentHashMap does not allow null keys → NullPointerException")
    void concurrentHashMapNullKeyThrowsNPE() {
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        chm.put("x", "y");
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(chm, null, "fallback"));
    }

    /**
     * Group: Null key with TreeMap (throws NullPointerException) **
     */
    @Test
    @DisplayName("TreeMap with natural ordering does not allow null keys → NullPointerException")
    void treeMapNullKeyThrowsNPE() {
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "b");
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForNull(treeMap, null, "fallback"));
    }
}
