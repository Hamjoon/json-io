import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_Test {

//     private WriteOptionsBuilder builder;

    class OtherLocal {

        public int x;
    }

//     class OtherLocal {

        public int x;
    }

    /**
     * Simple test class used for the include‑field tests.
     */
    static class Sample {

        public int a;

        public String b;

        private double c;
    }

    class Other {

        public int x;
    }

    /**
     * Helper class used for tests that need a distinct type.
     */
    static class EmptyClass {
    }

    static class DupClass {
    }

    static class FluentClass {
    }

    static class NullElementClass {
    }

    static class MutableClass {
    }

    static class OrderedClass {
    }

    static class MultiCallClass {
    }

    static class UnmodifiableClass {
    }

    static class SampleClass {
    }

//     class OtherLocal {

        public int x;
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
//         builder = new WriteOptionsBuilder();
    }

//     @Test
//     void addIncludedFieldsAddsSpecifiedFields() {
//         // GIVEN
//         Collection<String> fields = Arrays.asList("a", "b");
//         // WHEN
//         WriteOptionsBuilder returned = builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class, fields);
//         WriteOptions options = builder.build();
//         // THEN
//         assertSame(builder, returned, "addIncludedFields should return the same builder instance for chaining");
//         Set<String> included = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class);
//         assertNotNull(included, "Included fields set should not be null");
//         assertEquals(new HashSet<>(fields), included, "The included fields should match the supplied collection");
//     }

//     @Test
//     void addIncludedFieldsMergesWhenCalledMultipleTimes() {
//         // GIVEN
//         Collection<String> first = Collections.singletonList("a");
//         Collection<String> second = Arrays.asList("b", "c");
//         // WHEN
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class, first);
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class, second);
//         WriteOptions options = builder.build();
//         // THEN
//         Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
//         Set<String> actual = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class);
//         assertEquals(expected, actual, "Subsequent calls should merge with previously added fields");
//     }

//     @Test
//     void addIncludedFieldsWithEmptyCollectionDoesNotCreateEntry() {
//         // GIVEN
//         Collection<String> empty = Collections.emptyList();
//         // WHEN
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.EmptyClass.class, empty);
//         WriteOptions options = builder.build();
//         // THEN
//         // The map entry for EmptyClass should either be null or an empty set.
//         Set<String> included = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.EmptyClass.class);
//         assertTrue((included == null) || included.isEmpty(), "An empty collection should not result in a populated included‑fields set");
//     }

//     @Test
//     void addIncludedFieldsIsIndependentForDifferentClasses() {
//         // GIVEN
//         class OtherLocal {
// 
//             public int x;
//         }
//         Collection<String> sampleFields = Collections.singletonList("a");
//         Collection<String> otherFields = Collections.singletonList("x");
//         // WHEN
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class, sampleFields);
//         builder.addIncludedFields(OtherLocal.class, otherFields);
//         WriteOptions options = builder.build();
//         // THEN
//         assertEquals(Collections.singleton("a"), options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.Sample.class));
//         assertEquals(Collections.singleton("x"), options.getIncludedFields(OtherLocal.class));
//     }

//     @Test
//     void addIncludedFieldsWithEmptyCollectionDoesNotCreatePopulatedSet() {
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.EmptyClass.class, Collections.emptyList());
//         WriteOptions options = builder.build();
//         Set<String> included = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.EmptyClass.class);
//         assertTrue((included == null) || included.isEmpty(), "An empty collection should not result in a populated included‑fields set");
//     }

    @Test
    void addIncludedFieldsWithNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(SampleClass.class, null), "Passing a null collection should throw NullPointerException");
    }

    @Test
    void addIncludedFieldsWithNullClassThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(null, Collections.singletonList("fieldX")), "Passing a null class should throw NullPointerException");
    }

//     @Test
//     void addIncludedFieldsDeduplicatesDuplicateFieldNames() {
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.DupClass.class, Arrays.asList("dup", "dup", "unique"));
//         WriteOptions options = builder.build();
//         Set<String> expected = new HashSet<>(Arrays.asList("dup", "unique"));
//         assertEquals(expected, options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.DupClass.class));
//     }

//     @Test
//     void addIncludedFieldsReturnsSameBuilderInstance() {
//         WriteOptionsBuilder returned = builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.FluentClass.class, Collections.singletonList("field1"));
//         assertSame(builder, returned, "Method should return the same WriteOptionsBuilder instance");
//     }

//     @Test
//     void addIncludedFieldsHandlesNullElementInCollection() {
//         List<String> listWithNull = new ArrayList<>(Arrays.asList(null, "validField"));
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.NullElementClass.class, listWithNull);
//         WriteOptions options = builder.build();
//         Set<String> result = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.NullElementClass.class);
//         Set<String> expected = new LinkedHashSet<>(Arrays.asList(null, "validField"));
//         assertEquals(expected, result);
//     }

//     @Test
//     void addIncludedFieldsCopiesElementsFromMutableCollection() {
//         List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.MutableClass.class, mutable);
//         // mutate after the call
//         mutable.add("c");
//         WriteOptions options = builder.build();
//         Set<String> result = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.MutableClass.class);
//         Set<String> expected = new LinkedHashSet<>(Arrays.asList("a", "b"));
//         assertEquals(expected, result, "Stored set must not be affected by later modifications of the source collection");
//     }

//     @Test
//     void addIncludedFieldsPreservesInsertionOrder() {
//         List<String> ordered = Arrays.asList("first", "second", "third");
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.OrderedClass.class, ordered);
//         WriteOptions options = builder.build();
//         Set<String> result = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.OrderedClass.class);
//         assertTrue(result instanceof LinkedHashSet, "Returned set should be a LinkedHashSet");
//         Iterator<String> it = result.iterator();
//         assertEquals("first", it.next());
//         assertEquals("second", it.next());
//         assertEquals("third", it.next());
//     }

//     @Test
//     void addIncludedFieldsMultipleCallsUnionWithoutDuplicates() {
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.MultiCallClass.class, Arrays.asList("alpha", "beta"));
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.MultiCallClass.class, Arrays.asList("beta", "gamma", "delta"));
//         WriteOptions options = builder.build();
//         Set<String> expected = new HashSet<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
//         assertEquals(expected, options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.MultiCallClass.class));
//     }

//     @Test
//     void getIncludedFieldsReturnsUnmodifiableSet() {
//         builder.addIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.UnmodifiableClass.class, Arrays.asList("one", "two"));
//         WriteOptions options = builder.build();
//         Set<String> included = options.getIncludedFields(WriteOptionsBuilder_addIncludedFields_Test.UnmodifiableClass.class);
//         assertThrows(UnsupportedOperationException.class, () -> included.add("three"), "The set returned by getIncludedFields should be unmodifiable");
//     }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void addIncludedFieldsWithNonStringElementThrowsClassCastException() {
        // raw collection to bypass compile‑time generic check
        Collection raw = new ArrayList();
        raw.add("validField");
        // non‑String element
        raw.add(123);
        assertThrows(ClassCastException.class, () -> builder.addIncludedFields(SampleClass.class, raw), "Adding a non‑String element should result in ClassCastException");
    }

    @Test
    void addIncludedFieldsWithIteratorThrowingExceptionPropagates() {
        Collection<String> badCollection = new Collection<String>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<String> iterator() {
                throw new IllegalStateException("Iterator failure");
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(String s) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends String> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> builder.addIncludedFields(SampleClass.class, badCollection), "Exception from iterator should propagate");
        assertEquals("Iterator failure", ex.getMessage());
    }
}