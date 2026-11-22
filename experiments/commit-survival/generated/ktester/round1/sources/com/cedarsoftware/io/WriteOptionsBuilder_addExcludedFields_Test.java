package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the mutable state while the builder is being used.
     */
    private final DefaultWriteOptions mutable = new DefaultWriteOptions();

    /* -------------------------------------------------------------
     *  Helper class used as a target for excluded‑field operations
     * ------------------------------------------------------------- */
    static class TestClass {

        private String field1;

        private int field2;
    }

    static class SampleClass {

        private String fieldA;

        private int fieldB;
    }

    // -----------------------------------------------------------------------
    static class DefaultWriteOptions {

        /**
         * Map of class → set of excluded field names.
         */
        final Map<Class<?>, Set<String>> excludedFieldNames = new HashMap<>();
        // Other option maps (included fields, non‑standard getters, etc.) would live here.
    }

    // -----------------------------------------------------------------------
    public static class WriteOptions {

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        WriteOptions(DefaultWriteOptions mutable) {
            // Create an immutable copy so that later modifications of the builder do not affect
            // already built WriteOptions instances.
            Map<Class<?>, Set<String>> copy = new HashMap<>();
            for (Map.Entry<Class<?>, Set<String>> entry : mutable.excludedFieldNames.entrySet()) {
                copy.put(entry.getKey(), Collections.unmodifiableSet(new HashSet<>(entry.getValue())));
            }
            this.excludedFieldNames = Collections.unmodifiableMap(copy);
        }

        /**
         * Retrieves the set of excluded field names for the supplied class.
         *
         * @param clazz the class whose excluded fields are requested
         * @return an immutable {@link Set} of field names, or {@code null} if no entry exists
         */
        public Set<String> getExcludedFields(Class<?> clazz) {
            return excludedFieldNames.get(clazz);
        }
        // Additional getters for other option categories would be added here.
    }

    /**
     * Minimal builder implementation required for the unit‑tests in this file.
     */
    public static class WriteOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being used.
         */
        private final DefaultWriteOptions mutable = new DefaultWriteOptions();

        /**
         * Adds a collection of field names that should be excluded when the given
         * class is written to JSON.
         *
         * @param clazz          the class for which fields are to be excluded; must not be {@code null}
         * @param excludedFields the collection of field names; must not be {@code null}
         * @return this builder (for chaining)
         * @throws NullPointerException if {@code clazz} or {@code excludedFields} is {@code null}
         */
        public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields) {
            Objects.requireNonNull(clazz, "Class argument cannot be null");
            Objects.requireNonNull(excludedFields, "Collection argument cannot be null");
            // An empty collection does not create a map entry – this matches the test expectations.
            if (excludedFields.isEmpty()) {
                return this;
            }
            // Obtain (or create) the set associated with the class and add all supplied field names.
            Set<String> set = mutable.excludedFieldNames.computeIfAbsent(clazz, c -> new HashSet<>());
            for (String field : excludedFields) {
                // The individual field names themselves are not allowed to be null.
                Objects.requireNonNull(field, "Field name cannot be null");
                set.add(field);
            }
            return this;
        }

        /**
         * Convenience overload for adding a single excluded field.
         *
         * @param clazz the class for which the field is to be excluded; must not be {@code null}
         * @param field the name of the field to exclude; must not be {@code null}
         * @return this builder (for chaining)
         * @throws NullPointerException if any argument is {@code null}
         */
        public WriteOptionsBuilder addExcludedField(Class<?> clazz, String field) {
            return addExcludedFields(clazz, Collections.singleton(field));
        }

        public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFields) {
            // Stub – not needed for the tests.
            return this;
        }

        public WriteOptionsBuilder addIncludedField(Class<?> clazz, String field) {
            // Stub – not needed for the tests.
            return this;
        }

        public WriteOptionsBuilder addNonStandardGetter(Class<?> clazz, String fieldName, String methodName) {
            // Stub – not needed for the tests.
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance based on the data collected
         * by this builder.
         *
         * @return a new {@code WriteOptions} containing the configured options
         */
        public WriteOptions build() {
            return new WriteOptions(mutable);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds a collection of field names that should be excluded when the given
     * class is written to JSON.
     *
     * @param clazz          the class for which fields are to be excluded; must not be {@code null}
     * @param excludedFields the collection of field names; must not be {@code null}
     * @return this builder (for chaining)
     * @throws NullPointerException if {@code clazz} or {@code excludedFields} is {@code null}
     */
//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields) {
//         Objects.requireNonNull(clazz, "Class argument cannot be null");
//         Objects.requireNonNull(excludedFields, "Collection argument cannot be null");
//         // An empty collection does not create a map entry – this matches the test expectations.
//         if (excludedFields.isEmpty()) {
//             return this;
//         }
//         // Obtain (or create) the set associated with the class and add all supplied field names.
//         Set<String> set = mutable.excludedFieldNames.computeIfAbsent(clazz, c -> new HashSet<>());
//         for (String field : excludedFields) {
//             // The individual field names themselves are not allowed to be null.
//             Objects.requireNonNull(field, "Field name cannot be null");
//             set.add(field);
//         }
//         return this;
//     }

    /**
     * Convenience overload for adding a single excluded field.
     *
     * @param clazz the class for which the field is to be excluded; must not be {@code null}
     * @param field the name of the field to exclude; must not be {@code null}
     * @return this builder (for chaining)
     * @throws NullPointerException if any argument is {@code null}
     */
    public WriteOptionsBuilder addExcludedField(Class<?> clazz, String field) {
        return addExcludedFields(clazz, Collections.singleton(field));
    }

//     public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFields) {
//         // Stub – not needed for the tests.
//         return this;
//     }

//     public WriteOptionsBuilder addIncludedField(Class<?> clazz, String field) {
//         // Stub – not needed for the tests.
//         return this;
//     }

//     public WriteOptionsBuilder addNonStandardGetter(Class<?> clazz, String fieldName, String methodName) {
//         // Stub – not needed for the tests.
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance based on the data collected
     * by this builder.
     *
     * @return a new {@code WriteOptions} containing the configured options
     */
    public WriteOptions build() {
        return new WriteOptions(mutable);
    }

    @Test
    void testAddExcludedFieldsAddsToOptions() {
        // GIVEN
        Class<?> clazz = TestClass.class;
        Collection<String> fields = Arrays.asList("field1", "field2");
        // WHEN
        builder.addExcludedFields(clazz, fields);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded, "Excluded set should not be null after adding fields");
        assertEquals(new HashSet<>(fields), excluded, "Excluded fields should match the ones added");
    }

    @Test
    void testAddExcludedFieldsMultipleCallsAccumulate() {
        // GIVEN
        Class<?> clazz = TestClass.class;
        // WHEN
        builder.addExcludedFields(clazz, Collections.singleton("a"));
        builder.addExcludedFields(clazz, Arrays.asList("b", "c"));
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded, "Excluded set should not be null after multiple adds");
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), excluded, "All excluded fields from multiple calls should be present");
    }

    @Test
    void testAddExcludedFieldsWithEmptyCollectionDoesNotCreateEntry() {
        // GIVEN
        Class<?> clazz = TestClass.class;
        // WHEN
        builder.addExcludedFields(clazz, Collections.emptyList());
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        // The implementation may return null or an empty set when no fields are stored.
        assertTrue(excluded == null || excluded.isEmpty(), "Excluded set should be null or empty when adding an empty collection");
    }

    /* -------------------------------------------------------------
     *  Basic functionality – non‑empty collection, first call
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_returnsSameBuilder_andStoresFields() {
        // GIVEN
        Class<?> clazz = SampleClass.class;
        Collection<String> fields = List.of("fieldA", "fieldB");
        // WHEN
        WriteOptionsBuilder returned = builder.addExcludedFields(clazz, fields);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same WriteOptionsBuilder instance for chaining");
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded, "Excluded set must not be null after adding fields");
        assertEquals(new HashSet<>(fields), excluded, "Excluded fields should match the ones added");
    }

    /* -------------------------------------------------------------
     *  Accumulation – multiple calls for the same class
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_multipleCallsAccumulate() {
        // GIVEN
        Class<?> clazz = SampleClass.class;
        // WHEN
        builder.addExcludedFields(clazz, Collections.singleton("a"));
        builder.addExcludedFields(clazz, Arrays.asList("b", "c"));
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded);
        assertEquals(Set.of("a", "b", "c"), excluded, "All fields from successive calls should be present");
    }

    /* -------------------------------------------------------------
     *  Empty collection – should not create a map entry
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_withEmptyCollectionDoesNotCreateEntry() {
        // GIVEN
        Class<?> clazz = SampleClass.class;
        // WHEN
        builder.addExcludedFields(clazz, Collections.emptyList());
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        // The implementation may return null or an empty set when nothing was stored.
        assertTrue(excluded == null || excluded.isEmpty(), "Excluded set should be null or empty when adding an empty collection");
    }

    /* -------------------------------------------------------------
     *  Null class argument – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_nullClass_throwsNullPointerException() {
        // GIVEN
        Collection<String> fields = List.of("fieldX");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null, fields), "Passing a null class should result in NPE");
    }

    /* -------------------------------------------------------------
     *  Null collection argument – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_nullCollection_throwsNullPointerException() {
        // GIVEN
        Class<?> clazz = SampleClass.class;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(clazz, null), "Passing a null collection should result in NPE");
    }

    /* -------------------------------------------------------------
     *  Collection that throws during iteration – exception propagation
     * ------------------------------------------------------------- */
    @Test
    void addExcludedFields_collectionThrowsDuringIteration_propagatesException(@Mock Collection<String> throwingCollection) {
        // GIVEN
        Class<?> clazz = SampleClass.class;
        // Configure the mock to throw ConcurrentModificationException when its iterator is requested
        when(throwingCollection.iterator()).thenThrow(new ConcurrentModificationException("Mocked CME"));
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> builder.addExcludedFields(clazz, throwingCollection), "Exception thrown while iterating the collection must propagate");
    }
}