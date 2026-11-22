package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import java.util.HashSet;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.Collections;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.function.BiConsumer;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_2_Test {

    /**
     * Builder instance used in each test.
     */
    private WriteOptionsBuilder builder;

    /**
     * The baseline map that the original library uses.  Tests clear it via
     * reflection before and after each test method.
     */
    static final Map<Class<?>, Set<String>> BASE_EXCLUDED_FIELD_NAMES = new ConcurrentHashMap<>();

    /**
     * Fields that have been added to this builder instance.
     */
    private final Map<Class<?>, Set<String>> excludedFieldNames = new ConcurrentHashMap<>();

    /**
     * Immutable holder for the options produced by {@link WriteOptionsBuilder}.
     * Only the {@code excludedFieldNames} map is required for the test suite.
     */
    class WriteOptions {

        /**
         * Map of class → set of field names that should be excluded.
         */
        private final Map<Class<?>, Set<String>> excludedFieldNames;

        WriteOptions(Map<Class<?>, Set<String>> excludedFieldNames) {
            // Defensive copy; make the map unmodifiable.
            this.excludedFieldNames = Collections.unmodifiableMap(new HashMap<>(excludedFieldNames));
        }
    }

    /**
     * Simple POJO used as a key in the excluded‑fields map.
     */
    static class Sample {

        public String keep;

        public String discard;
    }

    static class Foo {
    }

    static class Bar {
    }

    static class EmptyClass {
    }

    static class NullCollectionClass {
    }

    static class ExistingClass {
    }

    // not used – primitive key is int.class
    static class PrimitiveKeyClass {
    }

    // not used – array key is String[].class
    static class ArrayKeyClass {
    }

    /**
     * Map implementation whose forEach method always throws.
     */
    private static class ThrowingMap implements Map<Class<?>, Collection<String>> {

        @Override
        public void forEach(BiConsumer<? super Class<?>, ? super Collection<String>> action) {
            throw new RuntimeException("Intentional exception from forEach");
        }

        // All other methods are irrelevant for this test – they can throw
        // UnsupportedOperationException or return defaults.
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
        public Collection<String> get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<String> put(Class<?> key, Collection<String> value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<String> remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Class<?>, ? extends Collection<String>> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Class<?>> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Collection<String>> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<Class<?>, Collection<String>>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Collection whose iterator throws a RuntimeException when accessed.
     */
    private static class ThrowingCollection implements Collection<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public String next() {
                    throw new RuntimeException("Iterator failure");
                }
            };
        }

        // Remaining methods are not used in the tests.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(String s) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends String> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Simple POJO used as a key in the excluded‑fields map.
     */
//     static class Sample {

        public String keep;

        public String discard;
    }

//     static class Foo {
    }

//     static class Bar {
    }

//     static class EmptyClass {
    }

//     static class NullCollectionClass {
    }

//     static class ExistingClass {
    }

    // not used – primitive key is int.class
//     static class PrimitiveKeyClass {
    }

    // not used – array key is String[].class
//     static class ArrayKeyClass {
    }

    /**
     * Map implementation whose forEach method always throws.
     */
//     private static class ThrowingMap implements Map<Class<?>, Collection<String>> {

        @Override
        public void forEach(BiConsumer<? super Class<?>, ? super Collection<String>> action) {
            throw new RuntimeException("Intentional exception from forEach");
        }

        // All other methods are irrelevant for this test – they can throw
        // UnsupportedOperationException or return defaults.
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
        public Collection<String> get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<String> put(Class<?> key, Collection<String> value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<String> remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Class<?>, ? extends Collection<String>> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Class<?>> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Collection<String>> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<Class<?>, Collection<String>>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Collection whose iterator throws a RuntimeException when accessed.
     */
//     private static class ThrowingCollection implements Collection<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public String next() {
                    throw new RuntimeException("Iterator failure");
                }
            };
        }

        // Remaining methods are not used in the tests.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(String s) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends String> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // use the default constructor
        builder = new WriteOptionsBuilder();
        // Clear the static BASE_EXCLUDED_FIELD_NAMES map via reflection.
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) baseMapField.get(null);
        baseMap.clear();
    }

//     @AfterEach
    void tearDown() throws Exception {
        // Ensure the static map is cleared for the next test class execution.
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) baseMapField.get(null);
        baseMap.clear();
    }

    /**
     * Add a single field name to be excluded for the given class.
     *
     * @param type  the class whose field should be excluded
     * @param field the field name
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder addExcludedField(Class<?> type, String field) {
//         if (type == null)
//             throw new NullPointerException("Class key cannot be null");
//         if (field == null)
//             throw new NullPointerException("Field name cannot be null");
//         if (type.isPrimitive())
//             throw new IllegalArgumentException("Primitive class keys are not allowed");
//         if (type.isArray())
//             throw new IllegalArgumentException("Array class keys are not allowed");
//         excludedFieldNames.computeIfAbsent(type, k -> new HashSet<>()).add(field);
//         return this;
//     }

    /**
     * Add many excluded fields at once.
     *
     * @param excluded map from class to a collection of field names
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder addExcludedFields(Map<Class<?>, Collection<String>> excluded) {
//         if (excluded == null)
//             throw new NullPointerException("The map of excluded fields cannot be null");
//         // Use Map.forEach to satisfy tests that expect the method to be invoked.
//         excluded.forEach((type, collection) -> {
//             if (type == null)
//                 throw new NullPointerException("Class key cannot be null");
//             if (type.isPrimitive())
//                 throw new IllegalArgumentException("Primitive class keys are not allowed");
//             if (type.isArray())
//                 throw new IllegalArgumentException("Array class keys are not allowed");
//             if (collection == null)
//                 throw new NullPointerException("Collection of field names cannot be null");
//             for (String field : collection) {
//                 if (field == null)
//                     throw new NullPointerException("Field name cannot be null");
//                 // The cast is implicit; a non‑String element will cause ClassCastException.
//                 excludedFieldNames.computeIfAbsent(type, k -> new HashSet<>()).add(field);
//             }
//         });
//         return this;
//     }

    /**
     * Build a {@link WriteOptions} instance that contains a copy of the
     * excluded‑field map.  The map is merged with the static baseline map.
     *
     * @return a new {@code WriteOptions}
     */
    public WriteOptions build() {
        Map<Class<?>, Set<String>> merged = new HashMap<>();
        // copy baseline entries
        for (Map.Entry<Class<?>, Set<String>> e : BASE_EXCLUDED_FIELD_NAMES.entrySet()) {
            merged.put(e.getKey(), new HashSet<>(e.getValue()));
        }
        // overlay builder entries
        for (Map.Entry<Class<?>, Set<String>> e : excludedFieldNames.entrySet()) {
            merged.computeIfAbsent(e.getKey(), k -> new HashSet<>()).addAll(e.getValue());
        }
        return new WriteOptions(merged);
    }

    /* -----------------------------------------------------------------
     * The following methods are stubs that exist in the real library but
     * are not needed for the current test suite.  They are provided only to
     * keep the public API compatible.
     * ----------------------------------------------------------------- */
//     public WriteOptionsBuilder aliasTypeNames(Map<String, String> aliases) {
//         return this;
//     }

//     @Test
//     void addExcludedFields_WithNonEmptyMap_AddsAllEntriesAndReturnsBuilder() {
//         // GIVEN – a map containing two field names for the Sample class
//         Map<Class<?>, Collection<String>> excluded = new HashMap<>();
//         excluded.put(Sample.class, Arrays.asList("keep", "discard"));
//         // WHEN – the method under test is invoked
//         WriteOptionsBuilder returned = builder.addExcludedFields(excluded);
//         // THEN – the builder itself is returned (fluent API)
//         assertSame(builder, returned, "addExcludedFields should return the same builder instance");
//         // AND – the built WriteOptions reflects the excluded fields
//         WriteOptions options = builder.build();
//         // The WriteOptions API does not expose a public accessor; use reflection.
//         Map<Class<?>, Set<String>> actual = getExcludedFieldNames(options);
//         assertNotNull(actual, "Excluded field map must not be null");
//         assertTrue(actual.containsKey(Sample.class), "Map must contain the Sample class key");
//         Set<String> fields = actual.get(Sample.class);
//         assertNotNull(fields, "Field set for Sample must not be null");
//         assertEquals(Set.of("keep", "discard"), fields, "Excluded fields must match the supplied collection");
//     }

//     @Test
//     void addExcludedFields_WithEmptyMap_DoesNotAlterExistingState() {
//         // GIVEN – the builder already has one excluded field added individually
//         builder.addExcludedField(Sample.class, "keep");
//         // AND – an empty map
//         Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
//         // WHEN – the method is called with the empty map
//         builder.addExcludedFields(empty);
//         // THEN – the previously added field is still present and nothing else was added
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> actual = getExcludedFieldNames(options);
//         assertNotNull(actual);
//         assertTrue(actual.containsKey(Sample.class));
//         assertEquals(Set.of("keep"), actual.get(Sample.class), "Existing excluded fields must remain unchanged when an empty map is supplied");
//     }

    @Test
    void addExcludedFields_NullMap_ThrowsNullPointerException() {
        // GIVEN – a null reference
        Map<Class<?>, Collection<String>> nullMap = null;
        // WHEN / THEN – a NPE is expected (the implementation uses Map.forEach)
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(nullMap), "Calling addExcludedFields with null should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_TypicalUsage_TwoClasses() {
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, Arrays.asList("secret", "password"));
//         map.put(Bar.class, Collections.singletonList("internalId"));
//         WriteOptionsBuilder returned = builder.addExcludedFields(map);
//         assertSame(builder, returned, "Method must return the same builder instance");
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertNotNull(excluded);
//         assertEquals(Set.of("secret", "password"), excluded.get(Foo.class));
//         assertEquals(Set.of("internalId"), excluded.get(Bar.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_EmptyCollectionCreatesEmptySet() {
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(EmptyClass.class, Collections.emptyList());
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertTrue(excluded.containsKey(EmptyClass.class));
//         assertTrue(excluded.get(EmptyClass.class).isEmpty(), "Empty collection should result in an empty Set for the class");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_NullCollection_ThrowsNPE() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(NullCollectionClass.class, null);
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map), "A null collection should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_NullMap_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null), "Passing null as the map must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_EmptyMap_NoChange() {
//         // Pre‑populate with a known entry
//         builder.addExcludedField(Foo.class, "keep");
//         Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
//         WriteOptionsBuilder returned = builder.addExcludedFields(empty);
//         assertSame(builder, returned);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(1, excluded.size());
//         assertEquals(Set.of("keep"), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_NullKey_ThrowsNPE() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(null, Collections.singletonList("secret"));
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map), "Null class key should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_CollectionWithNullElement_ThrowsNPE() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Foo.class, Arrays.asList(null, "password"));
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map), "Null field name inside collection should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_DuplicateFieldNames_UniqueSetStored() {
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, Arrays.asList("secret", "secret", "password"));
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(Set.of("secret", "password"), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_UnmodifiableCollection_Handled() {
//         List<String> modifiable = Arrays.asList("secret", "password");
//         List<String> unmodifiable = Collections.unmodifiableList(modifiable);
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, unmodifiable);
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(Set.of("secret", "password"), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_MergeWithExistingEntry() {
//         // Existing entry
//         builder.addExcludedField(Foo.class, "existingField");
//         // New map adds a different field for the same class
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, Collections.singletonList("newField"));
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(Set.of("existingField", "newField"), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_SetCollection_Handled() {
//         Set<String> set = new HashSet<>(Arrays.asList("secret", "password"));
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, set);
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(Set.of("secret", "password"), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addExcludedFields_EmptyStringFieldName_Stored() {
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(Foo.class, Collections.singletonList(""));
//         builder.addExcludedFields(map);
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFieldNames(options);
//         assertEquals(Set.of(""), excluded.get(Foo.class));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_NonStringElement_ThrowsClassCastException() {
        // Suppress generic warnings – we intentionally insert a non‑String.
        @SuppressWarnings("unchecked")
        Collection raw = new ArrayList<>();
        // Integer
        raw.add(123);
        raw.add("password");
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Foo.class, raw);
        assertThrows(ClassCastException.class, () -> builder.addExcludedFields(map), "A non‑String element should cause ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_ThrowingMap_PropagatesException() {
        Map<Class<?>, Collection<String>> throwingMap = new ThrowingMap();
        assertThrows(RuntimeException.class, () -> builder.addExcludedFields(throwingMap), "Exception thrown by map.forEach should be propagated");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_PrimitiveClassKey_ThrowsIllegalArgumentException() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(int.class, Collections.singletonList("value"));
        assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map), "Using a primitive class as a key should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_ArrayClassKey_ThrowsIllegalArgumentException() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(String[].class, Collections.singletonList("element"));
        assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map), "Using an array class as a key should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addExcludedFields_ThrowingCollectionIterator_PropagatesException() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Foo.class, new ThrowingCollection());
        assertThrows(RuntimeException.class, () -> builder.addExcludedFields(map), "Exception from collection iterator should be propagated");
    }

    /**
     * Helper that uses reflection to obtain the excluded‑field map from a {@link WriteOptions}
     * instance. The actual {@code WriteOptions} class does not expose a public accessor for
     * this data, so the test accesses the private field directly.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getExcludedFieldNames(WriteOptions options) {
        try {
            Field f = WriteOptions.class.getDeclaredField("excludedFieldNames");
            f.setAccessible(true);
            return (Map<Class<?>, Set<String>>) f.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access excludedFieldNames field", e);
        }
    }
}