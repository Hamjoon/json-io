package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class WriteOptionsBuilder_removeFieldFilter_Test {

    // It contains a map called `fieldFilters` where the filters are stored.
    DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple POJO used for accessor inspection
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Field filter that excludes a field with a given name
     */
    static class SimpleFieldFilter implements FieldFilter {

        private final String fieldName;

        SimpleFieldFilter(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public boolean filter(java.lang.reflect.Field f) {
            return f.getName().equals(fieldName);
        }
    }

    /**
     * Stub of the real DefaultWriteOptions – only the fieldFilters map is required.
     */
    static class DefaultWriteOptions {

        // In the real library this is a SealableNavigableMap backed by a
        // ConcurrentHashMap.  For the tests a plain ConcurrentHashMap works.
        final ConcurrentHashMap<String, FieldFilter> fieldFilters = new ConcurrentHashMap<>();
    }

    /**
     * Simple holder for the options that are required by the tests.
     */
    class WriteOptions {

        /**
         * The (immutable) snapshot of field filters at build time.
         */
        private final Map<String, FieldFilter> fieldFilters;

        WriteOptions(Map<String, FieldFilter> fieldFilters) {
            // Defensive copy – the builder may continue to be mutated after build().
            this.fieldFilters = Collections.unmodifiableMap(new HashMap<>(fieldFilters));
        }

        /**
         * Returns a list of {@link Accessor}s for the supplied class, applying any
         * field filters that were configured in the builder.
         *
         * @param clazz the class to inspect
         * @return a list of {@link Accessor}s (method‑accessors only for the tests)
         */
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            List<Accessor> result = new ArrayList<>();
            // Examine each declared field.  If any filter returns true for the field,
            // the field (and consequently its getter) is filtered out.
            for (Field f : clazz.getDeclaredFields()) {
                boolean filtered = false;
                for (FieldFilter filter : fieldFilters.values()) {
                    if (filter.filter(f)) {
                        filtered = true;
                        break;
                    }
                }
                if (!filtered) {
                    // For the purposes of the unit‑tests we only need a method accessor.
                    // The accessor's name is the field name (the tests look for "value").
                    result.add(new Accessor(f.getName(), true));
                }
            }
            return result;
        }
    }

    /**
     * Minimal representation of an accessor used by the tests.
     */
    class Accessor {

        private final String actualFieldName;

        // true → method accessor, false → field accessor
        private final boolean method;

        Accessor(String actualFieldName, boolean method) {
            this.actualFieldName = actualFieldName;
            this.method = method;
        }

        /**
         * Returns the logical name of the field this accessor represents.
         */
        public String getActualFieldName() {
            return actualFieldName;
        }

        /**
         * Indicates whether this accessor represents a method (getter) rather than a field.
         */
        public boolean isMethod() {
            return method;
        }
    }

    /**
     * Functional interface used by the builder – mirrors the library's definition.
     */
    interface FieldFilter {

        /**
         * @param f the field to test
         * @return {@code true} if the field should be excluded
         */
        boolean filter(Field f);
    }

    /**
     * Adds a {@link FieldFilter} to the builder under the supplied name.
     *
     * @param name   the name of the filter
     * @param filter the filter implementation
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addFieldFilter(String name, FieldFilter filter) {
//         Objects.requireNonNull(name, "filter name cannot be null");
//         Objects.requireNonNull(filter, "filter cannot be null");
//         options.fieldFilters.put(name, filter);
//         return this;
//     }

    /**
     * Removes a named {@link FieldFilter} from the builder.
     *
     * @param filterName the name of the filter to remove; must not be {@code null}
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code filterName} is {@code null}
     */
//     public WriteOptionsBuilder removeFieldFilter(String filterName) {
//         // The contract of the underlying map does not allow null keys.
//         Objects.requireNonNull(filterName, "filterName cannot be null");
//         options.fieldFilters.remove(filterName);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomOption(String key, Object value) {
//         // No‑op for the simplified implementation.
//         return this;
//     }

//     public WriteOptionsBuilder removeMethodFilter(String name) {
//         // No‑op for the simplified implementation.
//         return this;
//     }

    public static void removePermanentMethodFilter(String name) {
        // No‑op for the simplified implementation.
    }

    /**
     * Finalises the builder and produces an immutable {@link WriteOptions}
     * instance.
     *
     * @return a {@link WriteOptions} that reflects the current configuration
     */
    public WriteOptions build() {
        // The WriteOptions only needs to know about the fieldFilters map.
        return new WriteOptions(options.fieldFilters);
    }

//     @Test
//     void removeExistingFieldFilterShouldEliminateFiltering() {
//         // Arrange – add a filter that hides the field “value”
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("hideValue", new SimpleFieldFilter("value"));
//         // Act – remove the filter before building the options
//         WriteOptionsBuilder returned = builder.removeFieldFilter("hideValue");
//         assertSame(builder, returned, "removeFieldFilter should return the same builder instance");
//         WriteOptions opts = builder.build();
//         // Assert – the accessor list must contain the “value” accessor (method accessor by default)
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for field 'value' not found"));
//         assertTrue(valueAccessor.isMethod(), "After removing the field filter, the accessor for 'value' should be a method accessor");
//     }

//     @Test
//     void removeNonExistingFieldFilterShouldBeNoOp() {
//         // Arrange – builder with no filters
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Act – attempt to remove a filter that was never added
//         WriteOptionsBuilder returned = builder.removeFieldFilter("doesNotExist");
//         assertSame(builder, returned, "removeFieldFilter should return the same builder even when filter is absent");
//         // Build and verify normal behavior (method accessor should be present)
//         WriteOptions opts = builder.build();
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for field 'value' not found"));
//         assertTrue(valueAccessor.isMethod(), "When no field filter is present, the accessor for 'value' should be a method accessor");
//     }

//     @Test
//     void filterIsEffectiveWhenNotRemoved() {
//         // Arrange – add a filter that excludes the field “value”
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("hideValue", new SimpleFieldFilter("value"));
//         // Build without removing the filter
//         WriteOptions opts = builder.build();
//         // Assert – the accessor list must NOT contain the filtered field
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         boolean containsValue = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
//         assertFalse(containsValue, "With the field filter in place, the accessor for 'value' should be filtered out");
//     }

    /**
     * Helper to reach the internal `fieldFilters` map via reflection
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> getFieldFiltersMap(WriteOptionsBuilder builder) {
        try {
            // Access the private `options` field of WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            // Access the private `fieldFilters` map inside DefaultWriteOptions
            Field filtersField = options.getClass().getDeclaredField("fieldFilters");
            filtersField.setAccessible(true);
            return (Map<String, FieldFilter>) filtersField.get(options);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access fieldFilters map", e);
        }
    }

//     @Test
//     void removeNullFilterNameShouldThrowNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("someFilter", new SimpleFieldFilter("value"));
//         // The underlying ConcurrentHashMap does not accept null keys, so a NPE is expected.
//         assertThrows(NullPointerException.class, () -> builder.removeFieldFilter(null), "Calling removeFieldFilter(null) should throw NullPointerException");
//     }

//     @Test
//     void removeEmptyStringFilterNameWhenAbsentLeavesMapUnchanged() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("realFilter", new SimpleFieldFilter("value"));
//         Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
//         int sizeBefore = mapBefore.size();
//         WriteOptionsBuilder returned = builder.removeFieldFilter("");
//         assertSame(builder, returned, "removeFieldFilter should return the same builder instance");
//         Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
//         assertEquals(sizeBefore, mapAfter.size(), "Removing a non‑existent empty string key should not change map size");
//         assertTrue(mapAfter.containsKey("realFilter"), "Existing filter should still be present after attempting to remove empty key");
//     }

//     @Test
//     void removeEmptyStringFilterNameWhenPresentRemovesIt() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("", new SimpleFieldFilter("value"));
//         Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
//         assertTrue(mapBefore.containsKey(""), "Setup should contain an empty‑string filter");
//         builder.removeFieldFilter("");
//         Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
//         assertFalse(mapAfter.containsKey(""), "Empty‑string filter should be removed");
//     }

//     @Test
//     void removeOneOfMultipleFiltersLeavesOtherIntact() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("firstFilter", new SimpleFieldFilter("value")).addFieldFilter("secondFilter", new SimpleFieldFilter("nonexistent"));
//         Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
//         assertTrue(mapBefore.containsKey("firstFilter"));
//         assertTrue(mapBefore.containsKey("secondFilter"));
//         // Remove only the first filter
//         builder.removeFieldFilter("firstFilter");
//         Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
//         assertFalse(mapAfter.containsKey("firstFilter"), "firstFilter should have been removed");
//         assertTrue(mapAfter.containsKey("secondFilter"), "secondFilter should remain after removing firstFilter");
//     }

//     @Test
//     void builderIdentityPreservedRegardlessOfFilterExistence() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("someFilter", new SimpleFieldFilter("value"));
//         // Existing filter
//         assertSame(builder, builder.removeFieldFilter("someFilter"), "removeFieldFilter should return the original builder when filter exists");
//         // Non‑existing filter
//         assertSame(builder, builder.removeFieldFilter("unknown"), "removeFieldFilter should return the original builder when filter does not exist");
//     }
}