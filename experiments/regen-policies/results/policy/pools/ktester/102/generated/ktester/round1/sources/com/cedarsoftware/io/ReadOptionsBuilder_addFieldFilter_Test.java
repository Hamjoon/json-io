package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.Map;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addFieldFilter_Test {

    private ReadOptionsBuilder builder;

    /**
     * The mutable options object that is gradually configured.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * The concrete implementation of {@link ReadOptions} used by the builder.
     * It contains the logic for field filtering and for retrieving declared fields.
     */
    public static class DefaultReadOptions implements ReadOptions {

        /**
         * The list of field filters.  It is intentionally package‑private so that
         * the unit‑test class {@code ReadOptionsBuilder_addFieldFilter_Test} can
         * examine its contents directly.
         */
//         final List<FieldFilter> fieldFilters = new ArrayList<>();

        /**
         * Determines whether a given {@link Field} should be filtered out.
         *
         * @param f the field to test
         * @return {@code true} if any filter (in insertion order) returns {@code true}
         */
        private boolean fieldIsFiltered(Field f) {
            for (FieldFilter ff : fieldFilters) {
                // A {@code null} filter is allowed – invoking it would throw NPE,
                // which is the behaviour the tests expect.
                if (ff != null && ff.filter(f)) {
                    // short‑circuit on first positive filter
                    return true;
                }
            }
            return false;
        }

        /**
         * Returns a map of field name → {@link Field} for all declared fields of the
         * supplied class that are **not** filtered out.
         *
         * @param clazz the class whose fields are to be inspected
         * @return a map of unfiltered fields
         */
//         @Override
//         public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
//             Map<String, Field> result = new LinkedHashMap<>();
//             for (Field field : clazz.getDeclaredFields()) {
//                 if (!fieldIsFiltered(field)) {
//                     result.put(field.getName(), field);
//                 }
//             }
//             return result;
//         }
    }

    /**
     * Public contract for read‑options.  Only the method required by the tests is
     * declared here.
     */
    interface ReadOptions {

        /**
         * Retrieves a map of unfiltered declared fields for the given class.
         *
         * @param clazz the class to inspect
         * @return map of field name to {@link Field}
         */
        Map<String, Field> getDeepDeclaredFields(Class<?> clazz);
    }

    /**
     * Simple class used for generic field‑filter tests.
     */
    static class Sample {

        public int value;
    }

    /**
     * Class with two distinct fields to test name‑based filtering.
     */
    static class SampleTwoFields {

        public int target;

        public int other;
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    /**
     * Helper to obtain the private {@code fieldIsFiltered} method from
     * {@code ReadOptionsBuilder.DefaultReadOptions} and make it accessible.
     */
    private static Method getFieldIsFilteredMethod() throws Exception {
        Method m = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredMethod("fieldIsFiltered", Field.class);
        m.setAccessible(true);
        return m;
    }

    /**
     * Helper to retrieve the built {@code DefaultReadOptions} instance.
     */
    private static ReadOptionsBuilder.DefaultReadOptions buildOptions(ReadOptionsBuilder b) {
        return (ReadOptionsBuilder.DefaultReadOptions) b.build();
    }

    /**
     * Add a {@link FieldFilter} to the list of filters used when reading.
     *
     * @param filter the filter to add (may be {@code null}; the builder does not guard against it)
     * @return this builder for fluent usage
     */
//     public ReadOptionsBuilder addFieldFilter(FieldFilter filter) {
//         // The list is package‑private so the test code can inspect it.
//         options.fieldFilters.add(filter);
//         return this;
//     }

    /**
     * Build the immutable {@link ReadOptions} instance.
     *
     * @return a {@link ReadOptions} containing the configured state
     */
    public ReadOptions build() {
        // In the original library the options object is sealed; for the purpose
        // of the tests a simple reference is sufficient.
        return options;
    }

//     @Test
//     void addFieldFilter_returnsSameBuilder_andFiltersFields(@Mock FieldFilter filter) throws Exception {
//         // Arrange – the mock filter will filter out every field
//         when(filter.filter(any(Field.class))).thenReturn(true);
//         // Act – add the filter and build the options
//         ReadOptionsBuilder returned = builder.addFieldFilter(filter);
//         assertSame(builder, returned, "addFieldFilter should return the same builder for fluent usage");
//         com.cedarsoftware.io.ReadOptions readOptions = builder.build();
//         // Use reflection to call the public method getDeepDeclaredFields on the concrete options object
//         Method getDeepDeclaredFields = readOptions.getClass().getMethod("getDeepDeclaredFields", Class.class);
//         @SuppressWarnings("unchecked")
//         Map<String, Field> fields = (Map<String, Field>) getDeepDeclaredFields.invoke(readOptions, Sample.class);
//         // Assert – because the filter always returns true, no fields should be present
//         assertTrue(fields.isEmpty(), "All fields should be filtered out");
//         // Verify that the filter was actually consulted
//         verify(filter, atLeastOnce()).filter(any(Field.class));
//     }

//     @Test
//     void addFieldFilter_allowsMultipleFilters_andKeepsUnfilteredFields(@Mock FieldFilter filter) throws Exception {
//         // Arrange – this filter never filters out a field
//         when(filter.filter(any(Field.class))).thenReturn(false);
//         // Act
//         builder.addFieldFilter(filter);
//         com.cedarsoftware.io.ReadOptions readOptions = builder.build();
//         Method getDeepDeclaredFields = readOptions.getClass().getMethod("getDeepDeclaredFields", Class.class);
//         @SuppressWarnings("unchecked")
//         Map<String, Field> fields = (Map<String, Field>) getDeepDeclaredFields.invoke(readOptions, Sample.class);
//         // Assert – the field should be present because the filter returned false
//         assertEquals(1, fields.size(), "Field should not be filtered out");
//         assertTrue(fields.containsKey("value"), "Expected field name 'value' to be present");
//         // Verify that the filter was consulted exactly once for the single field
//         verify(filter, times(1)).filter(any(Field.class));
//     }

//     @Test
//     void addFieldFilter_neverFilters_returnsBuilder_andFieldIsNotFiltered(@Mock FieldFilter filter) throws Exception {
//         // Arrange – filter that never filters out a field
//         when(filter.filter(any(Field.class))).thenReturn(false);
//         // Act
//         ReadOptionsBuilder returned = builder.addFieldFilter(filter);
//         assertSame(builder, returned, "addFieldFilter should return the same builder for fluent usage");
//         ReadOptionsBuilder.DefaultReadOptions opts = buildOptions(builder);
//         // Verify internal storage via reflection
//         List<FieldFilter> internal = getInternalFilters(opts);
//         assertEquals(1, internal.size(), "Internal filter list should contain exactly one filter");
//         assertSame(filter, internal.get(0), "Stored filter should be the same instance that was added");
//         // Invoke private fieldIsFiltered on a sample field
//         Field sampleField = Sample.class.getDeclaredField("value");
//         Method fieldIsFiltered = getFieldIsFilteredMethod();
//         boolean filtered = (boolean) fieldIsFiltered.invoke(opts, sampleField);
//         // Assert – filter returns false, so field is not filtered
//         assertFalse(filtered, "fieldIsFiltered should return false when filter never filters");
//         // Verify interaction
//         verify(filter, times(1)).filter(sampleField);
//     }

//     @Test
//     void addFieldFilter_alwaysFilters_returnsBuilder_andFieldIsFiltered(@Mock FieldFilter filter) throws Exception {
//         // Arrange – filter that always filters out a field
//         when(filter.filter(any(Field.class))).thenReturn(true);
//         // Act
//         ReadOptionsBuilder returned = builder.addFieldFilter(filter);
//         assertSame(builder, returned, "addFieldFilter should return the same builder for fluent usage");
//         ReadOptionsBuilder.DefaultReadOptions opts = buildOptions(builder);
//         List<FieldFilter> internal = getInternalFilters(opts);
//         assertEquals(1, internal.size(), "Internal filter list should contain exactly one filter");
//         // Invoke private fieldIsFiltered
//         Field sampleField = Sample.class.getDeclaredField("value");
//         Method fieldIsFiltered = getFieldIsFilteredMethod();
//         boolean filtered = (boolean) fieldIsFiltered.invoke(opts, sampleField);
//         // Assert – field should be filtered
//         assertTrue(filtered, "fieldIsFiltered should return true when filter always filters");
//         // Verify interaction
//         verify(filter, times(1)).filter(sampleField);
//     }

    @Test
    void addFieldFilter_nullFilter_acceptedButLaterInvocationThrowsNPE() throws Exception {
        // Act – add a null filter (the builder does not guard against null)
        builder.addFieldFilter(null);
        ReadOptionsBuilder.DefaultReadOptions opts = buildOptions(builder);
        List<FieldFilter> internal = getInternalFilters(opts);
        assertEquals(1, internal.size(), "Null filter should be stored in the list");
        // Attempt to use the private fieldIsFiltered method – expect NPE
        Field sampleField = Sample.class.getDeclaredField("value");
        Method fieldIsFiltered = getFieldIsFilteredMethod();
        assertThrows(NullPointerException.class, () -> fieldIsFiltered.invoke(opts, sampleField), "Calling fieldIsFiltered when a null filter is present should throw NullPointerException");
    }

//     @Test
//     void addFieldFilter_multipleFilters_respectsInsertionOrder_andShortCircuits(@Mock FieldFilter filter1, @Mock FieldFilter filter2) throws Exception {
//         // Arrange – first filter returns true (short‑circuits), second returns false
//         when(filter1.filter(any(Field.class))).thenReturn(true);
//         when(filter2.filter(any(Field.class))).thenReturn(false);
//         // Act – add filters in order
//         builder.addFieldFilter(filter1);
//         builder.addFieldFilter(filter2);
//         ReadOptionsBuilder.DefaultReadOptions opts = buildOptions(builder);
//         // Verify internal ordering via reflection
//         List<FieldFilter> internal = getInternalFilters(opts);
//         assertEquals(2, internal.size(), "Two filters should be stored");
//         assertSame(filter1, internal.get(0), "First filter should be filter1");
//         assertSame(filter2, internal.get(1), "Second filter should be filter2");
//         // Invoke private fieldIsFiltered
//         Field sampleField = Sample.class.getDeclaredField("value");
//         Method fieldIsFiltered = getFieldIsFilteredMethod();
//         boolean filtered = (boolean) fieldIsFiltered.invoke(opts, sampleField);
//         // Assert – result should be true (first filter wins)
//         assertTrue(filtered, "fieldIsFiltered should return true because the first filter returns true");
//         // Verify short‑circuit behaviour: filter2 should never be called
//         verify(filter1, times(1)).filter(sampleField);
//         verify(filter2, never()).filter(any(Field.class));
//     }

    @Test
    void addFieldFilter_nameBasedFilter_behavesAccordingToFieldName() throws Exception {
        // Arrange – filter that only filters a field named "target"
        FieldFilter nameFilter = new FieldFilter() {

            @Override
            public boolean filter(Field f) {
                return "target".equals(f.getName());
            }
        };
        builder.addFieldFilter(nameFilter);
        ReadOptionsBuilder.DefaultReadOptions opts = buildOptions(builder);
        List<FieldFilter> internal = getInternalFilters(opts);
        assertEquals(1, internal.size(), "One name‑based filter should be stored");
        Method fieldIsFiltered = getFieldIsFilteredMethod();
        // Field named "target" – should be filtered
        Field targetField = SampleTwoFields.class.getDeclaredField("target");
        boolean targetFiltered = (boolean) fieldIsFiltered.invoke(opts, targetField);
        assertTrue(targetFiltered, "field named 'target' should be filtered");
        // Field named "other" – should NOT be filtered
        Field otherField = SampleTwoFields.class.getDeclaredField("other");
        boolean otherFiltered = (boolean) fieldIsFiltered.invoke(opts, otherField);
        assertFalse(otherFiltered, "field named 'other' should NOT be filtered");
    }

    /**
     * Retrieves the internal {@code fieldFilters} list from a {@code DefaultReadOptions}
     * instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<FieldFilter> getInternalFilters(ReadOptionsBuilder.DefaultReadOptions opts) throws Exception {
        Field f = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredField("fieldFilters");
        f.setAccessible(true);
        return (List<FieldFilter>) f.get(opts);
    }
}