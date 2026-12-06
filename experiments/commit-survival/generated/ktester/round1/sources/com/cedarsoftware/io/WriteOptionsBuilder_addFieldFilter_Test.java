package com.cedarsoftware.io;

import java.util.Map;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addFieldFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the mutable options that will eventually be used for writing.
     */
//     private final DefaultWriteOptions options = new DefaultWriteOptions();

    public interface JsonClassWriter {
        // writer contract
    }

//     public interface JsonClassWriter {
        // writer contract
    }

    /**
     * Simple holder for the map of field filters.
     */
    static class DefaultWriteOptions {

        /**
         * Map of filter name → {@link FieldFilter}.  Initialized lazily.
         */
        Map<String, FieldFilter> fieldFilters;
    }

    /**
     * The immutable options object returned by {@link #build()}.
     */
    public static class WriteOptions {

        private final DefaultWriteOptions internal;

        WriteOptions(DefaultWriteOptions internal) {
            this.internal = internal;
        }

        /**
         * Accessor used by the test suite via reflection.
         */
        public Map<String, FieldFilter> getFieldFilters() {
            return internal.fieldFilters;
        }
    }

    /**
     * Simple container for the {@code JsonClassWriter} contract.
     */
    class JsonWriter {

        /**
         * Writer contract – details are irrelevant for these tests.
         */
        public interface JsonClassWriter {
            // writer contract
        }
    }

    /**
     * Writer contract – details are irrelevant for these tests.
     */
//     public interface JsonClassWriter {
        // writer contract
    }

    /**
     * Writer contract – details are irrelevant for these tests.
     */
//     public interface JsonClassWriter {
        // writer contract
    }

    /**
     * Writer contract – details are irrelevant for these tests.
     */
//     public interface JsonClassWriter {
        // writer contract
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the public no‑arg constructor of the real builder
        builder = new WriteOptionsBuilder();
    }

    /**
     * Add a {@link FieldFilter} to the filter chain.  The filter is stored in a
     * map keyed by its name.  If a filter with the same name already exists it
     * is replaced – this matches the expected behaviour verified by the unit
     * tests.
     *
     * @param filterName the name of the filter; may be {@code null}
     * @param filter the filter instance; may be {@code null}
     * @return this builder instance for method‑chaining
     */
//     public WriteOptionsBuilder addFieldFilter(String filterName, FieldFilter filter) {
//         if (options.fieldFilters == null) {
//             options.fieldFilters = new HashMap<>();
//         }
//         options.fieldFilters.put(filterName, filter);
//         return this;
//     }

    /**
     * Example of another builder method – the real class contains many more.
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
//         // No‑op for test purposes.
//         return this;
//     }

    /**
     * Returns the built options – used internally by the library.
     */
//     public WriteOptions build() {
//         return new WriteOptions(options);
//     }

    /**
     * Helper that uses reflection to obtain the internal {@code fieldFilters}
     * map from the {@code WriteOptionsBuilder} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, FieldFilter> getFieldFilters(WriteOptionsBuilder b) throws Exception {
        // Access the private final field 'options' inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(b);
        // Access the private field 'fieldFilters' inside DefaultWriteOptions
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        return (Map<String, FieldFilter>) filtersField.get(options);
    }

    @Test
    void addFieldFilterAddsFilterAndReturnsBuilder() throws Exception {
        // given
        String filterName = "testFilter";
        FieldFilter filter = mock(FieldFilter.class);
        // when
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, filter);
        // then
        assertSame(builder, returned, "addFieldFilter should return the same builder instance for chaining");
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "The filter map should contain the supplied filter name");
        assertEquals(filter, map.get(filterName), "The stored filter should be the same instance that was added");
    }

    @Test
    void addFieldFilterWithSameNameOverridesPreviousFilter() throws Exception {
        // given
        String filterName = "duplicate";
        FieldFilter first = mock(FieldFilter.class);
        FieldFilter second = mock(FieldFilter.class);
        builder.addFieldFilter(filterName, first);
        // when
        builder.addFieldFilter(filterName, second);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertEquals(1, map.size(), "Only one entry should exist for the duplicated filter name");
        assertEquals(second, map.get(filterName), "The second filter should have replaced the first one");
    }

    @Test
    void addFieldFilterAcceptsNullFilter() throws Exception {
        // given
        String filterName = "nullFilter";
        // when
        builder.addFieldFilter(filterName, null);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "Map should contain the key even if the filter is null");
        assertNull(map.get(filterName), "The stored filter should be null as supplied");
    }

    @Test
    void addMultipleDistinctFiltersAccumulateEntries() throws Exception {
        // given
        FieldFilter filter1 = mock(FieldFilter.class);
        FieldFilter filter2 = mock(FieldFilter.class);
        // when
        builder.addFieldFilter("firstFilter", filter1);
        builder.addFieldFilter("secondFilter", filter2);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertEquals(2, map.size(), "Two distinct filters should result in two map entries");
        assertEquals(filter1, map.get("firstFilter"));
        assertEquals(filter2, map.get("secondFilter"));
    }

    @Test
    void addFieldFilterAcceptsNullFilterName() throws Exception {
        // given
        FieldFilter filter = mock(FieldFilter.class);
        // when
        builder.addFieldFilter(null, filter);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertTrue(map.containsKey(null), "Map should contain a null key");
        assertEquals(filter, map.get(null), "The value for the null key should be the supplied filter");
    }

    @Test
    void addFieldFilterAcceptsNullFilterObject() throws Exception {
        // given
        String filterName = "nullFilter";
        // when
        builder.addFieldFilter(filterName, null);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "Map should contain the provided key");
        assertNull(map.get(filterName), "The stored filter should be null as supplied");
    }

    @Test
    void addFieldFilterAcceptsWhitespaceOnlyName() throws Exception {
        // given
        String filterName = "   ";
        FieldFilter filter = mock(FieldFilter.class);
        // when
        builder.addFieldFilter(filterName, filter);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertTrue(map.containsKey(filterName), "Whitespace‑only name should be stored as a normal key");
        assertEquals(filter, map.get(filterName));
    }

    @Test
    void addFieldFilterOverridesExistingEntryWithSameName() throws Exception {
        // given
        String filterName = "dupFilter";
        FieldFilter first = mock(FieldFilter.class);
        FieldFilter second = mock(FieldFilter.class);
        builder.addFieldFilter(filterName, first);
        // when
        builder.addFieldFilter(filterName, second);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertEquals(1, map.size(), "Only one entry should exist for the duplicated filter name");
        assertEquals(second, map.get(filterName), "The second filter should have replaced the first one");
    }

    @Test
    void addFieldFilterSupportsMethodChaining() throws Exception {
        // given
        FieldFilter first = mock(FieldFilter.class);
        FieldFilter second = mock(FieldFilter.class);
        // when
        WriteOptionsBuilder returned = builder.addFieldFilter("first", first).addFieldFilter("second", second);
        // then
        assertSame(builder, returned, "Chained calls should return the original builder instance");
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertEquals(2, map.size(), "Map should contain both filters after chaining");
        assertEquals(first, map.get("first"));
        assertEquals(second, map.get("second"));
    }

    @Test
    void addFieldFilterChainingWithSameNameKeepsSingleEntry() throws Exception {
        // given
        FieldFilter first = mock(FieldFilter.class);
        FieldFilter second = mock(FieldFilter.class);
        // when
        builder.addFieldFilter("shared", first).addFieldFilter("shared", second);
        // then
        Map<String, FieldFilter> map = getFieldFilters(builder);
        assertEquals(1, map.size(), "Map should contain only one entry when the same name is used twice");
        assertEquals(second, map.get("shared"), "The last supplied filter should be stored");
    }
}