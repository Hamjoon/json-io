import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.util.SingletonMap;

@ExtendWith(MockitoExtension.class)
class SingletonMap_containsValue_Test {

    /**
     * Marker object that represents an un‑initialized value.
     */
    static final Object UNINITIALIZED = new Object();

//     private com.cedarsoftware.io.util.K key;

//     private com.cedarsoftware.io.util.V value;

    /**
     * An object whose {@code equals} method always throws a {@code RuntimeException}.
     */
    private static class ThrowingEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Intentional exception from equals");
        }
    }

    /**
     * An object whose {@code equals} method returns {@code true} for any argument, including {@code null}.
     */
    private static class AlwaysTrueEquals {

        @Override
        public boolean equals(Object obj) {
            return true;
        }
    }

    static Stream<Arguments> provideUninitializedCases() {
        return Stream.of(Arguments.of("any", false), Arguments.of(null, false));
    }

    static Stream<Arguments> provideInitializedNonNullCases() {
        return Stream.of(Arguments.of("test", true), Arguments.of("different", false), Arguments.of(null, false));
    }

    static Stream<Arguments> provideInitializedNullCases() {
        return Stream.of(Arguments.of((Object) null), Arguments.of("any"));
    }

    static Stream<Arguments> provideAfterClearCases() {
        return Stream.of(Arguments.of("any", false), Arguments.of(null, false));
    }

    static Stream<Arguments> provideDifferentTypesCases() {
        return Stream.of(Arguments.of("42", false), Arguments.of(true, false));
    }

    static Stream<Arguments> provideAlwaysTrueEqualsCases() {
        return Stream.of(Arguments.of("irrelevant"), Arguments.of((Object) null));
    }

    @Test
    @DisplayName("containsValue returns true when the stored value equals the argument")
    void containsValue_TrueWhenEqual() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertTrue(map.containsValue(42), "containsValue should return true for the exact stored value");
    }

    @Test
    @DisplayName("containsValue returns false when the stored value does not equal the argument")
    void containsValue_FalseWhenNotEqual() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertFalse(map.containsValue(99), "containsValue should return false for a different value");
    }

    @Test
    @DisplayName("containsValue returns false when the map is created with the no‑arg constructor (value uninitialized)")
    void containsValue_FalseWhenUninitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertFalse(map.containsValue(42), "containsValue should return false when the internal value is UNINITIALIZED");
    }

    @Test
    @DisplayName("containsValue returns false when the map is constructed with a null value (treated as UNINITIALIZED)")
    void containsValue_FalseWhenNullValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", null);
        assertFalse(map.containsValue(null), "containsValue should return false when the stored value is UNINITIALIZED (null supplied)");
    }

    @Test
    @DisplayName("containsValue returns false when argument is null but stored value is non‑null")
    void containsValue_FalseWhenArgumentNullButStoredNonNull() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "value");
        assertFalse(map.containsValue(null), "containsValue should return false when argument is null and stored value is not null");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] argument={0}")
    @MethodSource("provideUninitializedCases")
    void containsValue_Uninitialized(Object argument, boolean expected) {
        SingletonMap<String, String> map = new SingletonMap<>();
        boolean actual = map.containsValue(argument);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] argument={0} => expected={1}")
    @MethodSource("provideInitializedNonNullCases")
    void containsValue_InitializedNonNull(Object argument, boolean expected) {
        SingletonMap<String, String> map = new SingletonMap<>("k", "test");
        boolean actual = map.containsValue(argument);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] argument={0} => expect NPE")
    @MethodSource("provideInitializedNullCases")
    void containsValue_InitializedNull(Object argument) {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        assertThrows(NullPointerException.class, () -> map.containsValue(argument), "Calling containsValue when stored value is null should throw NPE");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] argument={0}")
    @MethodSource("provideAfterClearCases")
    void containsValue_AfterClear(Object argument, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        // resets internal value to UNINITIALIZED
        map.clear();
        boolean actual = map.containsValue(argument);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] stored=42 (Integer), argument={0} => expected={1}")
    @MethodSource("provideDifferentTypesCases")
    void containsValue_DifferentArgumentTypes(Object argument, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        boolean actual = map.containsValue(argument);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @Test
    @DisplayName("containsValue true for distinct String instance with same content")
    void containsValue_DistinctStringInstance() {
        String stored = new String("test");
        SingletonMap<String, String> map = new SingletonMap<>("k", stored);
        String argument = new String("test");
        assertTrue(map.containsValue(argument), "Distinct String instances with equal content should result in true");
    }

    // --------------------------------------------------------------------- //
    @Test
    @DisplayName("containsValue propagates RuntimeException from equals")
    void containsValue_ThrowingEquals() {
        ThrowingEquals stored = new ThrowingEquals();
        SingletonMap<String, ThrowingEquals> map = new SingletonMap<>("k", stored);
        assertThrows(RuntimeException.class, () -> map.containsValue("any"), "equals that throws should propagate the exception");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] argument={0} => expect true")
    @MethodSource("provideAlwaysTrueEqualsCases")
    void containsValue_AlwaysTrueEquals(Object argument) {
        AlwaysTrueEquals stored = new AlwaysTrueEquals();
        SingletonMap<String, AlwaysTrueEquals> map = new SingletonMap<>("k", stored);
        assertTrue(map.containsValue(argument), "AlwaysTrueEquals should cause containsValue to return true for any argument");
    }

    /**
     * Clears the map – resets the stored value to UNINITIALIZED.
     */
//     @Override
//     public void clear() {
//         this.key = null;
//         this.value = ((V) (UNINITIALIZED));
//     }

    /**
     * Returns true if the stored value equals the supplied argument.
     */
//     @Override
//     public boolean containsValue(Object argument) {
//         // UNINITIALIZED (or a real null) means “no value stored”.
//         if ((value == UNINITIALIZED) || (value == null)) {
//             return false;
//         }
//         // Let the stored value decide equality – this also propagates any
//         // RuntimeException thrown from its equals method (as required by a test).
//         return value.equals(argument);
//     }

    // -----------------------------------------------------------------
//     @Override
//     public int size() {
//         return (value == UNINITIALIZED) || (value == null) ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return Objects.equals(key, k) && (!isEmpty());
//     }

//     @Override
//     public com.cedarsoftware.io.util.V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

//     @Override
//     public com.cedarsoftware.io.util.V put(K k, V v) {
//         V old = (value == UNINITIALIZED) ? null : value;
//         this.key = k;
//         this.value = (v == null) ? ((V) (UNINITIALIZED)) : v;
//         return old;
//     }

//     @Override
//     public com.cedarsoftware.io.util.V remove(Object k) {
//         if (containsKey(k)) {
//             V old = value;
//             clear();
//             return old;
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (!m.isEmpty()) {
//             Map.Entry<? extends K, ? extends V> e = m.entrySet().iterator().next();
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         return isEmpty() ? Collections.emptySet() : Collections.singleton(key);
//     }

//     @Override
//     public Collection<V> values() {
//         return isEmpty() ? Collections.emptyList() : Collections.singleton(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty()) {
//             return Collections.emptySet();
//         }
//         return Collections.singleton(new AbstractMap.SimpleEntry<>(key, value));
//     }

    // for completeness.
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) (o)).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}