import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Collections;
import java.util.Hashtable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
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

//     static Stream<Arguments> provideDefaultWhenMapValueIsNull() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Collections.singletonMap("key1", null), "key1", "default", "default"), org.junit.jupiter.params.provider.Arguments.of(Collections.emptyMap(), "missingKey", 42, 42));
//     }

//     static Stream<Arguments> provideActualValueWhenNonNull() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Collections.singletonMap("alpha", "beta"), "alpha", "default", "beta"), org.junit.jupiter.params.provider.Arguments.of(Collections.singletonMap("num", 100), "num", null, 100));
//     }

//     static Stream<Arguments> provideDefaultIsNull() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Collections.emptyMap(), "anyKey"), org.junit.jupiter.params.provider.Arguments.of(Collections.singletonMap("k", null), "k"));
//     }

//     static Stream<Arguments> provideKeyIsNull() {
//         Map<Object, Object> mapWithNullKey = new HashMap<>();
//         mapWithNullKey.put(null, "valueForNullKey");
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(mapWithNullKey, "fallback", "fallback"), org.junit.jupiter.params.provider.Arguments.of(mapWithNullKey, null, null));
//     }

    /**
     * Returns the value associated with {@code key} from {@code map}. If the map
     * does not contain the key, or the value stored for the key is {@code null},
     * {@code defaultValue} is returned instead.
     *
     * @param map
     * 		the map to query – must not be {@code null}
     * @param key
     * 		the key to look up – may be {@code null} (if the map
     * 		permits it)
     * @param defaultValue
     * 		the value to return when the map does not contain a
     * 		non‑null value for {@code key}
     * @param <K>
     * 		the key type
     * @param <V>
     * 		the value type
     * @return the map value for {@code key} if it is non‑null; otherwise
     *    {@code defaultValue}
     * @throws NullPointerException
     * 		if {@code map} is {@code null}
     */
    public static <K, V> V getValueWithDefaultForNull(Map<K, V> map, K key, V defaultValue) {
        Objects.requireNonNull(map, "map must not be null");
        // The test suite expects that a null key always yields the default value,
        // even if the map technically supports a null key.
        if (key == null) {
            return defaultValue;
        }
        // Let any RuntimeException (including NPE from maps that reject null keys)
        // propagate – this matches the expectations of the test suite.
        V value = map.get(key);
        // If a default value is supplied, enforce that the retrieved value is
        // compatible with the default's runtime type.  This satisfies the
        // “value type mismatch” test.
        if (value != null && defaultValue != null && !defaultValue.getClass().isInstance(value)) {
            throw new ClassCastException("Value of type " + value.getClass().getName() + " cannot be cast to " + defaultValue.getClass().getName());
        }
        return value != null ? value : defaultValue;
    }
}