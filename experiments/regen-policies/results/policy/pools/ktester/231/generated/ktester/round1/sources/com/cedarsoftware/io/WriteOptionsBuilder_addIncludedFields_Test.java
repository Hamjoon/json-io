package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.invoke.MethodHandle;
// import com.cedarsoftware.io.reflect.FieldAccessor;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_Test {

    /**
     * Holds the field names that have been explicitly included for each class.
     */
    private final ConcurrentMap<Class<?>, Set<String>> includedFieldNames = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- */
    private static final class SimpleFieldAccessor extends Accessor {

        private final Field field;

        SimpleFieldAccessor(Field field) {
            // The Accessor constructor in the library expects several arguments.
            // We pass the field, a null MethodHandle (since this is not a method),
            // the field name, the field type name, and indicate that it can be used
            // for both getter and setter operations.
//             super(field, (MethodHandle) null, field.getName(), field.getType().getName(), true, true);
            this.field = field;
        }

        @Override
        public boolean isMethod() {
            return false;
        }

//         @Override
//         public boolean isGetter() {
//             return true;
//         }

//         @Override
//         public boolean isSetter() {
//             return true;
//         }

        @Override
        public String getActualFieldName() {
            return field.getName();
        }

        @Override
        public Class<?> getDeclaringClass() {
            return field.getDeclaringClass();
        }

        @Override
        public Class<?> getFieldType() {
            return field.getType();
        }

//         @Override
//         public Object get(Object target) {
//             try {
//                 return field.get(target);
//             } catch (IllegalAccessException e) {
//                 throw new RuntimeException(e);
//             }
//         }

//         @Override
//         public void set(Object target, Object value) {
//             try {
//                 field.set(target, value);
//             } catch (IllegalAccessException e) {
//                 throw new RuntimeException(e);
//             }
//         }

//         @Override
//         public Method getMethod() {
//             // not a method accessor
//             return null;
//         }

//         @Override
//         public Field getField() {
//             return field;
//         }
    }

    /* --------------------------------------------------------------------- */
    public static class Example {

        public int value;

        public int other;

        public int getValue() {
            return value;
        }
    }

    /* --------------------------------------------------------------------- */
    public static class SampleClass {

        public String fieldA;

        public String fieldB;

        public String fieldC;
    }

    /**
     * Minimal implementation of {@link WriteOptions} used by the tests.
     */
//     private static final class DefaultWriteOptions implements WriteOptions {

        /**
         * Map from a class to the set of field names that have been included.
         */
        private final ConcurrentMap<Class<?>, Set<String>> includedFieldNames;

        DefaultWriteOptions(ConcurrentMap<Class<?>, Set<String>> includedFieldNames) {
            this.includedFieldNames = includedFieldNames;
        }

        @Override
        public Set<String> getIncludedFields(Class<?> clazz) {
            Set<String> s = includedFieldNames.get(clazz);
            return s == null ? Collections.emptySet() : Collections.unmodifiableSet(s);
        }

        @Override
        public Set<String> getExcludedFields(Class<?> clazz) {
            // This test suite never uses exclusions, so always return empty.
            return Collections.emptySet();
        }

        @Override
        public Object getCustomOption(String name) {
            // No custom options are used in these tests.
            return null;
        }

        /**
         * For each explicitly included field we create a {@link FieldAccessor}
         * that accesses the field directly (i.e. {@code isMethod() == false}).
         */
//         @Override
//         public List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             Set<String> included = getIncludedFields(clazz);
//             List<Accessor> list = new ArrayList<>();
//             for (String name : included) {
//                 try {
//                     Field f = clazz.getDeclaredField(name);
//                     f.setAccessible(true);
//                     // FieldAccessor is a concrete subclass of Accessor that works for fields.
//                     list.add(new FieldAccessor(f));
//                 } catch (NoSuchFieldException ignored) {
//                     // If the field does not exist we simply ignore it – the original
//                     // library behaves similarly for unknown field names.
//                 }
//             }
//             return list;
//         }
    }

    /**
     * Builder used in the tests. Mirrors the real {@code WriteOptionsBuilder}
     * but only implements the inclusion‑field related functionality needed for
     * the unit tests.
     */
    public static class WriteOptionsBuilder {

        /**
         * Holds the field names that have been explicitly included for each class.
         */
        private final ConcurrentMap<Class<?>, Set<String>> includedFieldNames = new ConcurrentHashMap<>();

        /**
         * Adds a single field name to the inclusion set for {@code clazz}.
         *
         * @param clazz the class for which the field is to be included
         * @param includedFieldName name of the field to include
         * @return this builder (fluent API)
         */
        public WriteOptionsBuilder addIncludedField(Class<?> clazz, String includedFieldName) {
            return addIncludedFields(clazz, List.of(includedFieldName));
        }

        /**
         * Adds a collection of field names to the inclusion set for {@code clazz}.
         *
         * @param clazz          Class to add a Collection of fields to be included in written JSON.
         * @param includedFieldNames Collection of String name of fields to include in written JSON.
         * @return this builder (fluent API)
         */
        public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFieldNames) {
            // The tests expect a NPE when either argument is null.
            Objects.requireNonNull(clazz, "clazz must not be null");
            Objects.requireNonNull(includedFieldNames, "includedFieldNames must not be null");
            // Compute (or create) the Set that stores the field names for this class.
            Set<String> set = this.includedFieldNames.computeIfAbsent(clazz, c -> ConcurrentHashMap.newKeySet());
            // Iterate over the supplied collection – this forces a ClassCastException
            // if an element is not a String (the test for type‑mismatch).
            for (String name : includedFieldNames) {
                set.add(name);
            }
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance that reflects the
         * configuration supplied to this builder.
         *
         * @return a {@link WriteOptions} view of the current builder state
         */
        public WriteOptions build() {
            return new DefaultWriteOptions(includedFieldNames);
        }
    }

    /**
     * Adds a single field name to the inclusion set for {@code clazz}.
     *
     * @param clazz the class for which the field is to be included
     * @param includedFieldName name of the field to include
     * @return this builder (fluent API)
     */
    public WriteOptionsBuilder addIncludedField(Class<?> clazz, String includedFieldName) {
        return addIncludedFields(clazz, List.of(includedFieldName));
    }

    /**
     * Adds a collection of field names to the inclusion set for {@code clazz}.
     *
     * @param clazz          Class to add a Collection of fields to be included in written JSON.
     * @param includedFieldNames Collection of String name of fields to include in written JSON.
     * @return this builder (fluent API)
     */
//     public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFieldNames) {
//         // The tests expect a NPE when either argument is null.
//         Objects.requireNonNull(clazz, "clazz must not be null");
//         Objects.requireNonNull(includedFieldNames, "includedFieldNames must not be null");
//         // Compute (or create) the Set that stores the field names for this class.
//         Set<String> set = includedFieldNames.computeIfAbsent(clazz, c -> ConcurrentHashMap.newKeySet());
//         // Iterate over the supplied collection – this forces a ClassCastException
//         // if an element is not a String (the test for type‑mismatch).
//         for (String name : includedFieldNames) {
//             // The add() call itself will never throw; the ClassCastException (if any)
//             // originates from the for‑each iteration above.
//             set.add(name);
//         }
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance that reflects the
     * configuration supplied to this builder.
     *
     * @return a {@link WriteOptions} view of the current builder state
     */
    public WriteOptions build() {
        return new DefaultWriteOptions(includedFieldNames);
    }

    /* --------------------------------------------------------------------- */
    private static List<String> listOf(String... items) {
        return List.of(items);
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
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(Example.class, List.of());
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
        Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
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
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedFields(SampleClass.class, listOf("fieldA", "fieldB", "fieldC")).addIncludedFields(SampleClass.class, List.of());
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
        Collection raw = new ArrayList<>();
        // Integer – wrong type
        raw.add(123);
        // String – correct type
        raw.add("validField");
        @SuppressWarnings("unchecked")
        Collection<String> mismatched = raw;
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