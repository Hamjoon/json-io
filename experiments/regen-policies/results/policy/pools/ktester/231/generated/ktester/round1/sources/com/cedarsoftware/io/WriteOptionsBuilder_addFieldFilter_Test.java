package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addFieldFilter_Test {

    /**
     * The concrete options object that will be returned from {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Minimal {@code WriteOptions} contract required for the tests.
     */
    interface WriteOptions {

        /**
         * Returns a list of {@link Accessor} objects for the supplied class,
         * after applying any registered {@link FieldFilter}s.
         */
        List<Accessor> getAccessorsForClass(Class<?> clazz);
    }

    /**
     * FieldFilter that always returns {@code true}.
     */
    static class AlwaysTrueFieldFilter implements FieldFilter {

        @Override
        public boolean filter(java.lang.reflect.Field f) {
            return true;
        }
    }

    /**
     * FieldFilter that always returns {@code false}.
     */
    static class AlwaysFalseFieldFilter implements FieldFilter {

        @Override
        public boolean filter(java.lang.reflect.Field f) {
            return false;
        }
    }

    /**
     * Simple class with two public fields – used by the original functional tests.
     */
    static class Sample {

        public int a;

        public int b;
    }

    /**
     * Simple FieldFilter that filters out a field with a given name.
     */
    static class NameFieldFilter implements FieldFilter {

        private final String fieldName;

        NameFieldFilter(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public boolean filter(java.lang.reflect.Field f) {
            return f.getName().equals(fieldName);
        }
    }

    /**
     * Concrete implementation of {@link com.cedarsoftware.io.WriteOptions}.  It holds the map of
     * field filters and provides the logic to obtain the list of {@link Accessor}
     * objects for a given class, applying the filters.
     */
//     static class DefaultWriteOptions implements com.cedarsoftware.io.WriteOptions {

        /**
         * Map that stores the filters added via {@code addFieldFilter}.
         */
        private final Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();

        /**
         * Returns the map – used only by the test class via reflection.
         */
        Map<String, FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        @Override
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            List<Accessor> result = new ArrayList<>();
            // Only public fields are considered – this mirrors the behaviour of
            // the original library for the simple tests we have.
            for (Field f : clazz.getFields()) {
                boolean filteredOut = false;
                // Apply every filter that has been added.  A null filter is
                // treated as a no‑op (the original contract permits null values).
                for (FieldFilter ff : fieldFilters.values()) {
                    if (ff != null && ff.filter(f)) {
                        filteredOut = true;
                        break;
                    }
                }
                if (!filteredOut) {
                    // Accessor does not have a public constructor that takes only a Field.
                    // Use the most detailed constructor via reflection, supplying reasonable defaults.
                    try {
                        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
                        ctor.setAccessible(true);
                        Accessor accessor = ctor.newInstance(f, null, f.getName(), f.getName(), false, false);
                        result.add(accessor);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            return result;
        }
    }

    /**
     * Test data for the "basic functionality" group.
     */
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("myFilter", new AlwaysFalseFieldFilter(), Map.of("myFilter", new AlwaysFalseFieldFilter()), 1), Arguments.of("secondFilter", new AlwaysTrueFieldFilter(), Map.of("myFilter", new AlwaysFalseFieldFilter(), "secondFilter", new AlwaysTrueFieldFilter()), 2));
    }

    /**
     * Test data for the "null and empty names" group.
     */
    static Stream<Arguments> nullAndEmptyNamesProvider() {
        return Stream.of(Arguments.of((String) null, new AlwaysTrueFieldFilter(), (String) null), Arguments.of("", new AlwaysFalseFieldFilter(), ""));
    }

    /**
     * Test data for the "null filter value" group.
     */
    static Stream<Arguments> nullFilterValueProvider() {
        return Stream.of(Arguments.of("nullFilter", null));
    }

    /**
     * Test data for the "duplicate name replacement" group.
     */
    static Stream<Arguments> duplicateNameProvider() {
        return Stream.of(Arguments.of("dupFilter", new AlwaysFalseFieldFilter(), new AlwaysTrueFieldFilter()));
    }

    /**
     * Test data for the "special‑character name" group.
     */
    static Stream<Arguments> specialCharacterNameProvider() {
        return Stream.of(Arguments.of("spécial_ß_🚀", new AlwaysTrueFieldFilter()));
    }

    /**
     * Verify that a field filter added via {@code addFieldFilter} actually removes the matching field
     * from the list of accessors returned by {@link WriteOptions#getAccessorsForClass(Class)}.
     */
    @Test
    void testAddFieldFilterFiltersSpecifiedField() {
        // Build options without any field filter – both fields should be present.
        com.cedarsoftware.io.WriteOptions withoutFilter = new WriteOptionsBuilder().build();
        List<Accessor> originalAccessors = withoutFilter.getAccessorsForClass(Sample.class);
        List<String> originalNames = originalAccessors.stream().map(Accessor::getActualFieldName).collect(Collectors.toList());
        assertTrue(originalNames.contains("a"), "Original options should contain field 'a'");
        assertTrue(originalNames.contains("b"), "Original options should contain field 'b'");
        // Add a filter that removes field "a".
        FieldFilter filter = new NameFieldFilter("a");
        com.cedarsoftware.io.WriteOptions withFilter = new WriteOptionsBuilder().addFieldFilter("removeA", filter).build();
        List<Accessor> filteredAccessors = withFilter.getAccessorsForClass(Sample.class);
        List<String> filteredNames = filteredAccessors.stream().map(Accessor::getActualFieldName).collect(Collectors.toList());
        // Field "a" must be filtered out, while "b" remains.
        assertFalse(filteredNames.contains("a"), "Field 'a' should be filtered out");
        assertTrue(filteredNames.contains("b"), "Field 'b' should still be present");
    }

    /**
     * Adding a field filter does not affect fields that do not match the filter criteria.
     */
    @Test
    void testAddFieldFilterDoesNotAffectOtherFields() {
        // Add a filter that targets a non‑existent field; the resulting options should be unchanged.
        FieldFilter noOpFilter = new NameFieldFilter("nonExistent");
        com.cedarsoftware.io.WriteOptions opts = new WriteOptionsBuilder().addFieldFilter("noop", noOpFilter).build();
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        List<String> names = accessors.stream().map(Accessor::getActualFieldName).collect(Collectors.toList());
        assertTrue(names.contains("a"), "Field 'a' should be present when filter does not match");
        assertTrue(names.contains("b"), "Field 'b' should be present when filter does not match");
    }

    /**
     * Utility to obtain the internal {@code fieldFilters} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> getInternalFieldFilters(WriteOptionsBuilder builder) throws ReflectiveOperationException {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access the private 'fieldFilters' field of DefaultWriteOptions
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        return (Map<String, FieldFilter>) filtersField.get(options);
    }

    @ParameterizedTest(name = "[{index}] addFieldFilter basic functionality – name={0}")
    @MethodSource("basicFunctionalityProvider")
    void testAddFieldFilterBasicFunctionality(String filterName, FieldFilter filter, Map<String, FieldFilter> expectedMap, int expectedSize) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // For the second case we need to add the first filter before the second.
        if ("secondFilter".equals(filterName)) {
            builder.addFieldFilter("myFilter", new AlwaysFalseFieldFilter());
        }
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, filter);
        // Verify fluent API – the returned builder is the same instance.
        assertSame(builder, returned, "addFieldFilter should return the same builder instance");
        Map<String, FieldFilter> actual = getInternalFieldFilters(builder);
        assertEquals(expectedSize, actual.size(), "fieldFilters map should contain the expected number of entries");
        // Verify each expected entry is present and references the exact filter instance.
        expectedMap.forEach((key, expectedFilter) -> {
            assertTrue(actual.containsKey(key), "Map should contain key: " + key);
            assertSame(expectedFilter, actual.get(key), "Map entry for key '" + key + "' should reference the provided filter instance");
        });
    }

    @ParameterizedTest(name = "[{index}] addFieldFilter null/empty name – name={0}")
    @MethodSource("nullAndEmptyNamesProvider")
    void testAddFieldFilterNullAndEmptyNames(String filterName, FieldFilter filter, String expectedKey) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, filter);
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, FieldFilter> map = getInternalFieldFilters(builder);
        assertTrue(map.containsKey(expectedKey), "fieldFilters should contain the expected key (null or empty string)");
        assertSame(filter, map.get(expectedKey), "The stored filter should be the same instance that was passed in");
    }

    @ParameterizedTest(name = "[{index}] addFieldFilter null filter value – name={0}")
    @MethodSource("nullFilterValueProvider")
    void testAddFieldFilterNullFilterValue(String filterName, FieldFilter filter) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, filter);
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, FieldFilter> map = getInternalFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "Map should contain the provided key");
        assertNull(map.get(filterName), "The value associated with the key should be null");
    }

    @ParameterizedTest(name = "[{index}] addFieldFilter duplicate name replacement – name={0}")
    @MethodSource("duplicateNameProvider")
    void testAddFieldFilterDuplicateNameReplacement(String filterName, FieldFilter firstFilter, FieldFilter secondFilter) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First addition
        builder.addFieldFilter(filterName, firstFilter);
        // Second addition with the same name – should overwrite
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, secondFilter);
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, FieldFilter> map = getInternalFieldFilters(builder);
        assertEquals(1, map.size(), "Map should contain exactly one entry after duplicate insertion");
        assertSame(secondFilter, map.get(filterName), "The value for the duplicate key should be the second filter (overwrite behavior)");
    }

    @ParameterizedTest(name = "[{index}] addFieldFilter special‑character name – name={0}")
    @MethodSource("specialCharacterNameProvider")
    void testAddFieldFilterSpecialCharacterName(String filterName, FieldFilter filter) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, filter);
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, FieldFilter> map = getInternalFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "Map should contain the Unicode/emoji key");
        assertSame(filter, map.get(filterName), "The stored filter should be the same instance that was provided");
    }
}