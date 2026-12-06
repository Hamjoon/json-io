package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import static com.cedarsoftware.util.CollectionUtilities.listOf;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_Test {

    /**
     * Simple POJO used for the tests.
     */
    public static class Example {

        public int value;

        public int other;

        public int getValue() {
            return value;
        }
    }

    /**
     * Another POJO used for the JSON‑IO test cases.
     */
    public static class SampleClass {

        public String fieldA;

        public String fieldB;

        public String fieldC;
    }

    /**
     * Verify that {@code addIncludedFields(Class, Collection)} stores the supplied field names
     * in the built {@link WriteOptions} instance.
     */
    @Test
    void testAddIncludedFieldsStoresNames() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(Example.class, listOf("value"));
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(Example.class);
        assertNotNull(included, "Included fields set should never be null");
        assertTrue(included.contains("value"), "The field name 'value' must be present");
        assertEquals(1, included.size(), "Only the explicitly added field should be present");
    }

    /**
     * Adding fields for the same class more than once should accumulate the names.
     */
    @Test
    void testAddIncludedFieldsAccumulates() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(Example.class, listOf("value")).addIncludedFields(Example.class, listOf("other"));
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(Example.class);
        assertTrue(included.containsAll(listOf("value", "other")), "Both 'value' and 'other' should be present after two calls");
        assertEquals(2, included.size(), "Exactly two field names should be stored");
    }

    /**
     * Adding an empty collection should leave the included‑field set unchanged (i.e. empty).
     */
    @Test
    void testAddIncludedFieldsEmptyCollection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(Example.class, // empty collection
        List.of());
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(Example.class);
        assertTrue(included.isEmpty(), "Including an empty collection must result in an empty set");
    }

    /**
     * When a field is explicitly included, the accessor list for that class must contain a
     * field accessor (not a method accessor) for the same logical name.
     */
    @Test
    void testAccessorReflectsExplicitInclusion() {
        WriteOptions opts = new WriteOptionsBuilder().addIncludedFields(Example.class, listOf("value")).build();
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        // Find the accessor that corresponds to the logical name "value"
        Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
        // Because we explicitly included the field, the accessor should be a field accessor,
        // i.e. it must NOT be a method accessor.
        assertFalse(valueAccessor.isMethod(), "Explicitly included field should be accessed via field accessor, not method accessor");
    }

    /**
     * Normal behaviour – first call adds two field names for a class that has no prior
     * inclusion set. The builder should return itself and the internal map must contain
     * exactly the supplied names.
     */
    @Test
    void testAddIncludedFields_Normal_FirstCall() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addIncludedFields(SampleClass.class, listOf("fieldA", "fieldB"));
        // verify fluent API
        assertSame(builder, returned, "Method should return the same builder instance");
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(SampleClass.class);
        assertEquals(Set.of("fieldA", "fieldB"), included, "Included set must contain exactly the supplied field names");
    }

    /**
     * Normal behaviour – second call on the same class adds a new field and a duplicate.
     * Because the underlying collection is a Set, the duplicate is ignored and the final
     * set contains three distinct names.
     */
    @Test
    void testAddIncludedFields_Normal_SecondCallAccumulates() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(SampleClass.class, listOf("fieldA", "fieldB")).addIncludedFields(SampleClass.class, listOf("fieldB", "fieldC"));
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(SampleClass.class);
        assertEquals(Set.of("fieldA", "fieldB", "fieldC"), included, "Duplicate field should be ignored; set must contain three distinct names");
    }

    /**
     * Normal behaviour – adding an empty collection must not modify the existing inclusion set.
     */
    @Test
    void testAddIncludedFields_Normal_EmptyCollectionNoChange() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(SampleClass.class, listOf("fieldA", "fieldB", "fieldC")).addIncludedFields(SampleClass.class, // empty collection
        List.of());
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(SampleClass.class);
        assertEquals(Set.of("fieldA", "fieldB", "fieldC"), included, "Empty collection should leave the inclusion set unchanged");
    }

    /**
     * Null handling – passing a null class should cause a NullPointerException because
     * ConcurrentHashMap does not accept null keys.
     */
    @Test
    void testAddIncludedFields_NullClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(null, listOf("fieldX")), "Null class argument must cause NullPointerException");
    }

    /**
     * Null handling – passing a null collection should cause a NullPointerException when
     * {@code addAll(null)} is invoked.
     */
    @Test
    void testAddIncludedFields_NullCollection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(SampleClass.class, null), "Null collection argument must cause NullPointerException");
    }

    /**
     * Type mismatch – the collection contains an element that cannot be cast to {@code String}.
     * Adding it to the internal {@code Set<String>} should throw {@code ClassCastException}.
     */
    @Test
    void testAddIncludedFields_TypeMismatch() {
        // Create a collection that pretends to be a Collection<String> but actually holds an Integer.
        Collection raw = new ArrayList<>();
        // Integer
        raw.add(123);
        // String
        raw.add("validField");
        @SuppressWarnings("unchecked")
        Collection<String> // unchecked cast to satisfy method signature
        mismatched = raw;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(ClassCastException.class, () -> builder.addIncludedFields(SampleClass.class, mismatched), "Adding a non‑String element must result in ClassCastException");
    }

    /**
     * Collection iteration failure – a custom {@link Collection} whose iterator throws a
     * {@link RuntimeException} during traversal. The exception should propagate from
     * {@code addIncludedFields}.
     */
    @Test
    void testAddIncludedFields_CollectionIterationFailure() {
        Collection<String> failingCollection = new Collection<>() {

            @Override
            public int size() {
                return 1;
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
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        throw new RuntimeException("Iterator failure");
                    }
                };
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
                return true;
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
                // Trigger iteration over the supplied collection
                for (String ignored : c) {
                    /* no‑op */
                }
                return true;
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
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.addIncludedFields(SampleClass.class, failingCollection), "Iterator exception must propagate as RuntimeException");
        assertEquals("Iterator failure", ex.getMessage(), "Exception message should match the one thrown by the iterator");
    }
}
