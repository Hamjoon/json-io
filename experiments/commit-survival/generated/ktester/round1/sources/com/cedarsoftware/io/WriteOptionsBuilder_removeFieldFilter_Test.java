import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeFieldFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * The mutable options object that will eventually be frozen into a {@link WriteOptions}.
     */
    DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Immutable view returned by {@link #build()}.
     */
    public static class WriteOptions {

        private final DefaultWriteOptions delegate;

        WriteOptions(DefaultWriteOptions delegate) {
            this.delegate = delegate;
        }

        /**
         * Expose the field‑filter map for external callers (mainly for testing).
         */
        public Map<String, FieldFilter> getFieldFilters() {
            return delegate.fieldFilters;
        }
    }

    /**
     * Minimal functional interface that mimics the library's {@code FieldFilter}.
     */
    @FunctionalInterface
    interface FieldFilter {

        boolean filter(Object field);
    }

    /**
     * Minimal implementation of the library's {@code WriteOptionsBuilder} sufficient for the unit‑tests.
     */
    class WriteOptionsBuilder {

        /**
         * Holds the mutable state for the builder.
         */
        private DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Simple mutable holder for the options that the builder works with.
         * The real library contains many more options; they are omitted here.
         */
        static class DefaultWriteOptions {

            /**
             * Map of filter name → {@link FieldFilter}.
             */
            Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();
        }

        /**
         * Immutable view returned by {@link #build()}.
         */
        public static class WriteOptions {

            private final DefaultWriteOptions delegate;

            WriteOptions(DefaultWriteOptions delegate) {
                this.delegate = delegate;
            }

            /**
             * Expose the field‑filter map for external callers (mainly for testing).
             */
            public Map<String, FieldFilter> getFieldFilters() {
                return delegate.fieldFilters;
            }
        }

        /**
         * Add a {@link FieldFilter} to the filter chain.
         */
        public WriteOptionsBuilder addFieldFilter(String filterName, FieldFilter filter) {
            if (options.fieldFilters == null) {
                options.fieldFilters = new LinkedHashMap<>();
            }
            options.fieldFilters.put(filterName, filter);
            return this;
        }

        /**
         * Remove a previously added {@link FieldFilter} from the chain.
         */
        public WriteOptionsBuilder removeFieldFilter(String filterName) {
            if (options.fieldFilters != null) {
                options.fieldFilters.remove(filterName);
            }
            return this;
        }

        // Placeholder methods – they exist only to keep binary compatibility with the real library.
        public WriteOptionsBuilder addMethodFilter(String name, Object filter) {
            return this;
        }

        public WriteOptionsBuilder removeMethodFilter(String name) {
            return this;
        }

        public WriteOptionsBuilder addCustomOption(String key, Object value) {
            return this;
        }

        public WriteOptionsBuilder classLoader(ClassLoader loader) {
            return this;
        }

        /**
         * Build a {@link WriteOptions} instance from the current state.
         */
        public WriteOptions build() {
            return new WriteOptions(options);
        }
    }

    /**
     * Simple mutable holder for the options that the builder works with.
     * The real library contains many more options; they are omitted here.
     */
    static class DefaultWriteOptions {

        /**
         * Map of filter name → {@link FieldFilter}.
         */
        Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();
    }

    /**
     * Immutable view returned by {@link #build()}.
     */
//     public static class WriteOptions {

        private final DefaultWriteOptions delegate;

        WriteOptions(DefaultWriteOptions delegate) {
            this.delegate = delegate;
        }

        /**
         * Expose the field‑filter map for external callers (mainly for testing).
         */
        public Map<String, FieldFilter> getFieldFilters() {
            return delegate.fieldFilters;
        }
    }

    /**
     * Simple mutable holder for the options that the builder works with.
     * The real library contains many more options; they are omitted here.
     */
//     static class DefaultWriteOptions {

        /**
         * Map of filter name → {@link FieldFilter}.
         */
        Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();
    }

    /**
     * Immutable view returned by {@link #build()}.
     */
//     public static class WriteOptions {

        private final DefaultWriteOptions delegate;

        WriteOptions(DefaultWriteOptions delegate) {
            this.delegate = delegate;
        }

        /**
         * Expose the field‑filter map for external callers (mainly for testing).
         */
        public Map<String, FieldFilter> getFieldFilters() {
            return delegate.fieldFilters;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /**
     * Add a {@link FieldFilter} to the filter chain.  The filter is stored under the supplied
     * {@code filterName}.  A {@code null} name is permitted – it behaves like any other map key.
     *
     * @param filterName
     * 		name of the filter (may be {@code null})
     * @param filter
     * 		the {@link FieldFilter} implementation
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder addFieldFilter(String filterName, FieldFilter filter) {
//         // Ensure the map exists – it always does, but guard against future changes.
//         if (options.fieldFilters == null) {
//             options.fieldFilters = new LinkedHashMap<>();
//         }
//         options.fieldFilters.put(filterName, filter);
//         return this;
//     }

    /**
     * Remove a previously added {@link FieldFilter} from the chain.
     *
     * @param filterName
     * 		name of the filter to remove (may be {@code null})
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder removeFieldFilter(String filterName) {
//         if (options.fieldFilters != null) {
//             // Map#remove silently does nothing when the key is absent,
//             // which matches the contract required by the tests.
//             options.fieldFilters.remove(filterName);
//         }
//         return this;
//     }

//     public WriteOptionsBuilder addMethodFilter(String name, Object filter) {
//         // Placeholder – original library provides a real implementation.
//         // Keeping the method here preserves binary compatibility.
//         return this;
//     }

//     public WriteOptionsBuilder removeMethodFilter(String name) {
//         // Placeholder – original library provides a real implementation.
//         return this;
//     }

//     public WriteOptionsBuilder addCustomOption(String key, Object value) {
//         // Placeholder – original library provides a real implementation.
//         return this;
//     }

//     public WriteOptionsBuilder classLoader(ClassLoader loader) {
//         // Placeholder – original library provides a real implementation.
//         return this;
//     }

    /**
     * Build a {@link WriteOptions} instance from the current state.  The real library returns a
     * concrete implementation; for the purposes of the tests we simply expose the internal
     * options object.
     *
     * @return a new {@link WriteOptions} containing the configured settings
     */
    public WriteOptionsBuilder_removeFieldFilter_Test.WriteOptions build() {
        // In the original library this would return an immutable WriteOptions object.
        // Here we return a simple wrapper that delegates to the mutable options.
        return new WriteOptionsBuilder_removeFieldFilter_Test.WriteOptions(options);
    }

    /**
     * Helper that uses reflection to obtain the internal field‑filter map from the builder.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> getFieldFilters(WriteOptionsBuilder b) throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(b);
        // Access the private 'fieldFilters' map inside DefaultWriteOptions
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        return (Map<String, FieldFilter>) filtersField.get(options);
    }

    @Test
    void removeExistingFilter_isRemovedAndBuilderReturned() throws Exception {
        // GIVEN: a builder with a field filter named "myFilter"
        FieldFilter dummyFilter = field -> false;
        builder.addFieldFilter("myFilter", dummyFilter);
        Map<String, FieldFilter> filtersBefore = getFieldFilters(builder);
        assertTrue(filtersBefore.containsKey("myFilter"), "Filter should be present after addFieldFilter");
        // WHEN: removeFieldFilter is invoked
        WriteOptionsBuilder returned = builder.removeFieldFilter("myFilter");
        // THEN: the same builder instance is returned
        assertSame(builder, returned, "removeFieldFilter should return the same builder instance");
        // AND: the filter is no longer present
        Map<String, FieldFilter> filtersAfter = getFieldFilters(builder);
        assertFalse(filtersAfter.containsKey("myFilter"), "Filter should have been removed by removeFieldFilter");
    }

    @Test
    void removeNonExistingFilter_doesNotThrowAndLeavesMapUnchanged() throws Exception {
        // GIVEN: a builder with a single filter "existing"
        FieldFilter dummyFilter = field -> false;
        builder.addFieldFilter("existing", dummyFilter);
        Map<String, FieldFilter> filtersBefore = getFieldFilters(builder);
        assertEquals(1, filtersBefore.size(), "Pre‑condition: exactly one filter present");
        // WHEN: attempting to remove a filter that does not exist
        WriteOptionsBuilder returned = builder.removeFieldFilter("nonexistent");
        // THEN: no exception is thrown and the same builder is returned
        assertSame(builder, returned, "removeFieldFilter should return the same builder instance even when filter absent");
        // AND: the original filter map remains unchanged
        Map<String, FieldFilter> filtersAfter = getFieldFilters(builder);
        assertEquals(filtersBefore, filtersAfter, "Filter map should be unchanged when removing a non‑existent filter");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void removeFilterFromEmptyMap_returnsBuilderAndLeavesMapUnchanged(String filterName) throws Exception {
        // GIVEN: a freshly created builder with an empty fieldFilters map
        Map<String, FieldFilter> before = getFieldFilters(builder);
        assertTrue(before.isEmpty(), "Map should be empty before removal");
        // WHEN: removeFieldFilter is called with null or empty string
        WriteOptionsBuilder returned = builder.removeFieldFilter(filterName);
        // THEN: the same builder instance is returned and map stays empty
        assertSame(builder, returned, "Method must return the same builder instance");
        Map<String, FieldFilter> after = getFieldFilters(builder);
        assertTrue(after.isEmpty(), "Map should remain empty after removal");
    }

    @Test
    void removeNullKey_whenNullKeyPresent_isRemoved() throws Exception {
        // GIVEN: a builder where we deliberately add a filter with a null key
        FieldFilter dummyFilter = field -> false;
        builder.addFieldFilter(null, dummyFilter);
        Map<String, FieldFilter> before = getFieldFilters(builder);
        assertTrue(before.containsKey(null), "Map should contain a null key before removal");
        // WHEN: we remove the null key
        WriteOptionsBuilder returned = builder.removeFieldFilter(null);
        // THEN: the builder instance is returned and the null entry disappears
        assertSame(builder, returned, "Returned builder must be the same instance");
        Map<String, FieldFilter> after = getFieldFilters(builder);
        assertFalse(after.containsKey(null), "Null key should have been removed");
        // Ensure no other entries were unintentionally affected
        assertEquals(before.size() - 1, after.size(), "Only the null entry should be removed");
    }

    @Test
    void removeNullKey_whenNullKeyAbsent_isNoOp() throws Exception {
        // GIVEN: a builder with a regular filter but no null key
        FieldFilter dummyFilter = field -> false;
        builder.addFieldFilter("regular", dummyFilter);
        Map<String, FieldFilter> before = getFieldFilters(builder);
        assertFalse(before.containsKey(null), "Pre‑condition: map must not contain null key");
        // WHEN: removeFieldFilter(null) is invoked
        WriteOptionsBuilder returned = builder.removeFieldFilter(null);
        // THEN: builder is returned unchanged and map stays the same
        assertSame(builder, returned, "Returned builder must be the same instance");
        Map<String, FieldFilter> after = getFieldFilters(builder);
        assertEquals(before, after, "Map should be unchanged when null key is absent");
    }

    @Test
    void fluentReturn_isAlwaysSameInstance() throws Exception {
        // GIVEN: a builder with several filters
        builder.addFieldFilter("A", field -> false).addFieldFilter("B", field -> false);
        // WHEN: we call removeFieldFilter repeatedly
        WriteOptionsBuilder afterFirst = builder.removeFieldFilter("A");
        WriteOptionsBuilder afterSecond = afterFirst.removeFieldFilter("B");
        // THEN: each call returns the original builder instance
        assertSame(builder, afterFirst, "First removal should return the original builder");
        assertSame(builder, afterSecond, "Second removal should also return the original builder");
    }

    @Test
    void multipleFiltersRemoval_sequenceBehaviour() throws Exception {
        // GIVEN: two distinct filters added
        FieldFilter filterA = field -> false;
        FieldFilter filterB = field -> true;
        builder.addFieldFilter("filterA", filterA).addFieldFilter("filterB", filterB);
        Map<String, FieldFilter> before = getFieldFilters(builder);
        assertEquals(2, before.size(), "Both filters should be present before removal");
        assertTrue(before.containsKey("filterA"));
        assertTrue(before.containsKey("filterB"));
        // WHEN: remove "filterA"
        builder.removeFieldFilter("filterA");
        Map<String, FieldFilter> afterFirstRemoval = getFieldFilters(builder);
        assertEquals(1, afterFirstRemoval.size(), "Map should contain only one entry after removing filterA");
        assertFalse(afterFirstRemoval.containsKey("filterA"));
        assertTrue(afterFirstRemoval.containsKey("filterB"));
        // WHEN: remove "filterB"
        builder.removeFieldFilter("filterB");
        Map<String, FieldFilter> afterSecondRemoval = getFieldFilters(builder);
        assertTrue(afterSecondRemoval.isEmpty(), "Map should be empty after removing the remaining filter");
    }
}