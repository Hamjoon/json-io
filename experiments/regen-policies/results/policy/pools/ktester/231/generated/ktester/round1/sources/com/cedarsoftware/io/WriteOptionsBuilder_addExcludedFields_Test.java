package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import java.util.Collection;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_Test {

    /**
     * The mutable options object that will be handed to the user when {@link #build()} is called.
     */
    final DefaultWriteOptions options = new DefaultWriteOptions();

    // -------------------------------------------------------------------------
//     static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map from a class to the set of field names that should be excluded.
         */
//         final Map<Class<?>, Set<String>> excludedFieldNames = new java.util.HashMap<>();

        @Override
        public Set<String> getExcludedFields(Class<?> clazz) {
            // Return an empty set rather than {@code null} when nothing has been added.
            return excludedFieldNames.getOrDefault(clazz, java.util.Collections.emptySet());
        }

//         @Override
//         public java.util.List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             // The real library builds a sophisticated list of Accessors.  For the
//             // purpose of the unit‑tests we can delegate to the original implementation
//             // (which is already present in the library) by simply returning the
//             // result of the existing method on the original WriteOptions instance.
//             // Because this class implements the same interface, the default behaviour
//             // from the library will be used.
//             return WriteOptionsBuilder.this.options.getAccessorsForClass(clazz);
//         }
    }

    /**
     * Simple POJO used for the tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Adds a collection of field names that should be excluded when writing JSON for the given class.
     *
     * @param clazz          the class for which fields are to be excluded; must not be {@code null}
     * @param excludedFields a collection of field names; must not be {@code null}
     * @return this builder (for method‑chaining)
     */
//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields) {
//         // ----- contract checks -------------------------------------------------
//         Objects.requireNonNull(clazz, "clazz cannot be null");
//         Objects.requireNonNull(excludedFields, "excludedFields cannot be null");
//         // verify every element is either null or a String – otherwise the test expects a ClassCastException
//         for (Object o : excludedFields) {
//             if (o != null && !(o instanceof String)) {
//                 throw new ClassCastException("Excluded field collection contains a non‑String element: " + o);
//             }
//         }
//         // ----- actual work ----------------------------------------------------
//         // obtain (or create) the Set that holds the excluded field names for this class
//         Set<String> set = options.excludedFieldNames.computeIfAbsent(clazz, c -> new HashSet<>());
//         // add everything – nulls are allowed, duplicates are automatically removed by the Set
//         set.addAll((Collection<? extends String>) excludedFields);
//         return this;
//     }

    /**
     * Returns an immutable {@link WriteOptions} instance that reflects the state of this builder.
     */
    public WriteOptions build() {
        return options;
    }

    @Test
    void testAddExcludedFieldsSingle() {
        Collection<String> excluded = List.of("value");
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        assertTrue(opts.getExcludedFields(Example.class).contains("value"), "Excluded fields should contain 'value'");
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(hasValueAccessor, "Accessors should not contain an entry for the excluded field 'value'");
    }

    @Test
    void testAddExcludedFieldsMultiple() {
        Collection<String> excluded = List.of("value", "nonExistent");
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        assertTrue(opts.getExcludedFields(Example.class).containsAll(List.of("value", "nonExistent")), "Excluded fields should contain both 'value' and 'nonExistent'");
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(hasValueAccessor, "Accessors should not contain an entry for the excluded field 'value'");
    }

    @Test
    void testAddExcludedFieldsEmptyCollectionHasNoEffect() {
        Collection<String> excluded = List.of();
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        assertTrue(opts.getExcludedFields(Example.class).isEmpty(), "Excluded fields should be empty when adding an empty collection");
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertTrue(hasValueAccessor, "Accessors should still contain 'value' when no fields are excluded");
    }

    @Test
    void addExcludedFields_newEntry_createsSetAndAddsElements() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fields = List.of("fieldA", "fieldB");
        WriteOptionsBuilder returned = builder.addExcludedFields(String.class, fields);
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(String.class);
        assertEquals(2, excluded.size(), "Exactly two fields should be stored");
        assertTrue(excluded.containsAll(List.of("fieldA", "fieldB")), "Stored set must contain both 'fieldA' and 'fieldB'");
    }

    @Test
    void addExcludedFields_mergeWithExistingEntry_preservesPreviousValues() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Integer.class, List.of("fieldA"));
        builder.addExcludedFields(Integer.class, List.of("fieldX", "fieldY"));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Integer.class);
        assertEquals(3, excluded.size(), "Set should contain the original plus the newly added fields");
        assertTrue(excluded.containsAll(List.of("fieldA", "fieldX", "fieldY")), "All expected field names must be present");
    }

    @Test
    void addExcludedFields_emptyCollectionCreatesEmptySet() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Date.class, List.of());
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Date.class);
        assertNotNull(excluded, "The set for the class should be non‑null");
        assertTrue(excluded.isEmpty(), "The set should be empty when an empty collection is added");
    }

    @Test
    void addExcludedFields_nullClass_throwsNullPointerException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null, List.of("anyField")), "Passing a null class should result in NullPointerException");
    }

    @Test
    void addExcludedFields_nullCollection_throwsNullPointerException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(Boolean.class, null), "Passing a null collection should result in NullPointerException");
    }

    @Test
    void addExcludedFields_duplicateFieldNames_areDeduplicated() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Long.class, List.of("dup", "dup", "unique"));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Long.class);
        assertEquals(2, excluded.size(), "Duplicate entries should be collapsed by the Set");
        assertTrue(excluded.containsAll(List.of("dup", "unique")), "Set must contain the unique field names only");
    }

    @Test
    void addExcludedFields_collectionContainsNullElement_allowsNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Short.class, List.of("valid", null));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Short.class);
        assertEquals(2, excluded.size(), "Set should contain both the valid name and the null entry");
        assertTrue(excluded.contains("valid"), "Valid field name must be present");
        assertTrue(excluded.contains(null), "Null element must be present in the set");
    }

    @Test
    void addExcludedFields_collectionWithNonStringElement_throwsClassCastException() {
        // Build a raw collection that mixes a String and an Integer.
        List raw = new ArrayList();
        raw.add("validField");
        // non‑String element
        raw.add(123);
        @SuppressWarnings("unchecked")
        Collection<String> mixed = raw;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(ClassCastException.class, () -> builder.addExcludedFields(Object.class, mixed), "A non‑String element in the collection should cause a ClassCastException");
    }
}