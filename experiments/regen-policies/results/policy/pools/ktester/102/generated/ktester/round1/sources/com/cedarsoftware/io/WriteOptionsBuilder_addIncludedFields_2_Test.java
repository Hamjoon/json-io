import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_2_Test {

//     private WriteOptionsBuilder builder;

    class SampleA {

        String a;

        int b;
    }

    class SampleB {

        String x;
    }

//     class SampleA {

        String a;

        int b;
    }

//     class SampleB {

        String x;
    }

    /**
     * A custom map that throws a RuntimeException from {@code forEach}.
     */
    private static class ThrowingMap implements Map<Class<?>, Collection<String>> {

        @Override
        public void forEach(BiConsumer<? super Class<?>, ? super Collection<String>> action) {
            throw new RuntimeException("Intentional failure from forEach");
        }

        // -----------------------------------------------------------------
        // The remaining Map methods are irrelevant for this test – they can
        // delegate to an internal delegate or simply throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        private final Map<Class<?>, Collection<String>> delegate = new HashMap<>();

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
        public Collection<String> get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Collection<String> put(Class<?> key, Collection<String> value) {
            return delegate.put(key, value);
        }

        @Override
        public Collection<String> remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends Class<?>, ? extends Collection<String>> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<Class<?>> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Collection<String>> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<Class<?>, Collection<String>>> entrySet() {
            return delegate.entrySet();
        }
    }

//     class SampleA {

        String a;

        int b;
    }

//     class SampleB {

        String x;
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for every test method – we will spy it where needed
//         builder = new WriteOptionsBuilder();
    }

    /**
     * Creates a spy of a fresh {@link WriteOptionsBuilder}.
     */
//     private WriteOptionsBuilder spyBuilder() {
//         return Mockito.spy(new WriteOptionsBuilder());
//     }

    private static Stream<Arguments> normalCases() {
        // map, expected number of invocations (total), description
        Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
        Map<Class<?>, Collection<String>> single = new HashMap<>();
        single.put(String.class, Arrays.asList("firstName", "lastName"));
        Map<Class<?>, Collection<String>> multiple = new HashMap<>();
        multiple.put(Integer.class, Collections.singletonList("value"));
        multiple.put(Double.class, Collections.emptyList());
        Map<Class<?>, Collection<String>> immutable = new HashMap<>();
        immutable.put(String.class, Collections.unmodifiableList(Arrays.asList("first", "last")));
        Map<Class<?>, Collection<String>> withNullElement = new HashMap<>();
        withNullElement.put(String.class, Arrays.asList(null, "name"));
        Map<Class<?>, Collection<String>> emptyString = new HashMap<>();
        emptyString.put(String.class, Collections.singletonList(""));
        Map<Class<?>, Collection<String>> primitiveKey = new HashMap<>();
        primitiveKey.put(int.class, Collections.singletonList("VALUE"));
        Map<Class<?>, Collection<String>> arrayKey = new HashMap<>();
        arrayKey.put(String[].class, Collections.singletonList("length"));
        Map<Class<?>, Collection<String>> concurrentKey = new HashMap<>();
        concurrentKey.put(ConcurrentHashMap.class, Collections.singletonList("size"));
        Map<Class<?>, Collection<String>> manyEntries = new HashMap<>();
        manyEntries.put(String.class, Collections.singletonList("field1"));
        manyEntries.put(Boolean.class, Collections.singletonList("value"));
        manyEntries.put(Date.class, Collections.singletonList("time"));
        manyEntries.put(BigDecimal.class, Collections.singletonList("amount"));
        return Stream.of(Arguments.of(empty, 0, "empty map – no delegation"), Arguments.of(single, 1, "single entry"), Arguments.of(multiple, 2, "multiple entries, one empty collection"), Arguments.of(immutable, 1, "unmodifiable collection"), Arguments.of(withNullElement, 1, "collection containing a null element"), Arguments.of(emptyString, 1, "collection containing an empty string"), Arguments.of(primitiveKey, 1, "primitive class key"), Arguments.of(arrayKey, 1, "array class key"), Arguments.of(concurrentKey, 1, "concurrent map class key"), Arguments.of(manyEntries, 4, "more than two entries"));
    }

//     @Test
//     void addIncludedFields_multipleClasses_addsAllFieldsAndReturnsBuilder() {
//         // GIVEN – a map that contains several classes and a collection of field names
//         Map<Class<?>, Collection<String>> included = new HashMap<>();
//         // simple POJOs used only for their Class objects
//         class SampleA {
// 
//             String a;
// 
//             int b;
//         }
//         class SampleB {
// 
//             String x;
//         }
//         included.put(SampleA.class, Arrays.asList("a", "b"));
//         included.put(SampleB.class, Collections.singleton("x"));
//         // WHEN – the method under test is invoked
//         WriteOptionsBuilder returned = builder.addIncludedFields(included);
//         WriteOptions options = builder.build();
//         // THEN – the builder instance is returned (fluent API)
//         assertSame(builder, returned, "addIncludedFields should return the same builder instance");
//         // AND – the resulting WriteOptions contains the expected mappings
//         Map<Class<?>, Set<String>> actual = getIncludedFieldNames(options);
//         assertNotNull(actual, "includedFieldNames map must not be null");
//         assertEquals(2, actual.size(), "There should be two entries in the included field map");
//         Set<String> aFields = actual.get(SampleA.class);
//         assertNotNull(aFields, "SampleA entry must exist");
//         assertTrue(aFields.containsAll(Arrays.asList("a", "b")), "SampleA should contain both field names");
//         Set<String> bFields = actual.get(SampleB.class);
//         assertNotNull(bFields, "SampleB entry must exist");
//         assertTrue(bFields.contains("x"), "SampleB should contain the single field name");
//     }

//     @Test
//     void addIncludedFields_emptyMap_doesNotAlterBuilder() {
//         // GIVEN – an empty map
//         Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
//         // WHEN – the method is called
//         WriteOptionsBuilder returned = builder.addIncludedFields(empty);
//         WriteOptions options = builder.build();
//         // THEN – the builder is returned unchanged
//         assertSame(builder, returned, "addIncludedFields should return the same builder instance");
//         // AND – the included field map in the resulting WriteOptions is empty
//         Map<Class<?>, Set<String>> actual = getIncludedFieldNames(options);
//         assertTrue((actual == null) || actual.isEmpty(), "When an empty map is supplied, the included field map should be empty or null");
//     }

    /**
     * Wraps a raw map into a {@code Map<Class<?>, Collection<String>>} with an unchecked cast.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Collection<String>> rawToTyped(Map raw) {
        return raw;
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("normalCases")
//     void addIncludedFields_delegatesCorrectly(Map<Class<?>, Collection<String>> map, int expectedInvocations, String _description) {
//         // GIVEN
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN
//         WriteOptionsBuilder returned = spy.addIncludedFields(map);
//         // THEN – fluent API
//         assertSame(spy, returned, "Method must return the same builder instance");
//         // AND – correct number of delegations to the overloaded method
//         verify(spy, times(expectedInvocations)).addIncludedFields(Mockito.any(Class.class), Mockito.anyCollection());
//     }

//     @Test
//     void addIncludedFields_nullMap_throwsNPE() {
//         // GIVEN
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> spy.addIncludedFields(null), "Passing a null map must result in NullPointerException");
//     }

//     @Test
//     void addIncludedFields_nullCollection_forKey_throwsNPE() {
//         // GIVEN
//         Map raw = new HashMap<>();
//         // null collection
//         raw.put(String.class, null);
//         Map<Class<?>, Collection<String>> map = rawToTyped(raw);
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> spy.addIncludedFields(map), "Null collection value should propagate a NullPointerException");
//     }

//     @Test
//     void addIncludedFields_nullKey_throwsNPE() {
//         // GIVEN
//         Map raw = new HashMap<>();
//         // null key
//         raw.put(null, Collections.singletonList("field"));
//         Map<Class<?>, Collection<String>> map = rawToTyped(raw);
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> spy.addIncludedFields(map), "Null class key should cause NullPointerException");
//     }

//     @Test
//     void addIncludedFields_keyNotAClass_throwsClassCastException() {
//         // GIVEN – raw map where the key is a plain String, not a Class
//         Map raw = new HashMap<>();
//         raw.put("NotAClass", Collections.singletonList("field1"));
//         Map<Class<?>, Collection<String>> map = rawToTyped(raw);
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> spy.addIncludedFields(map), "A non‑Class key must trigger ClassCastException");
//     }

//     @Test
//     void addIncludedFields_valueNotACollection_throwsClassCastException() {
//         // GIVEN – raw map where the value is an Integer instead of a Collection
//         Map raw = new HashMap<>();
//         // illegal value
//         raw.put(String.class, 42);
//         Map<Class<?>, Collection<String>> map = rawToTyped(raw);
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> spy.addIncludedFields(map), "A non‑Collection value must trigger ClassCastException");
//     }

//     @Test
//     void addIncludedFields_customMapThrowsRuntimeException_propagates() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> throwingMap = new ThrowingMap();
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.addIncludedFields(throwingMap), "Exception from map.forEach must propagate");
//         assertEquals("Intentional failure from forEach", ex.getMessage());
//     }

//     @Test
//     void addIncludedFields_callsOverloadedMethodWithExactArguments() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(String.class, Arrays.asList("first", "last"));
//         WriteOptionsBuilder spy = spyBuilder();
//         // WHEN
//         spy.addIncludedFields(map);
//         // THEN – verify that the overloaded method receives the exact collection instance
//         ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
//         verify(spy, times(1)).addIncludedFields(eq(String.class), captor.capture());
//         Collection<String> captured = captor.getValue();
//         assertSame(map.get(String.class), captured, "The collection passed to the overloaded method must be the same instance supplied in the map");
//     }

    /**
     * Helper that extracts the {@code includedFieldNames} map from a {@link WriteOptions}
     * instance via reflection. This is used because the public API of {@code WriteOptions}
     * in this version of the library does not expose a getter for that map.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Class<?>, Set<String>> getIncludedFieldNames(WriteOptions options) {
//         try {
//             Field field = WriteOptions.class.getDeclaredField("includedFieldNames");
//             field.setAccessible(true);
//             return ((Map<Class<?>, Set<String>>) (field.get(options)));
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException("Unable to access includedFieldNames field via reflection", e);
//         }
//     }
}