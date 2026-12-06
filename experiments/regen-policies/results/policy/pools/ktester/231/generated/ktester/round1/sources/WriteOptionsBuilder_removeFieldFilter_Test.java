package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;

class WriteOptionsBuilder_removeFieldFilter_Test {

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

    @Test
    void removeExistingFieldFilterShouldEliminateFiltering() {
        // Arrange – add a filter that hides the field “value”
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("hideValue", new SimpleFieldFilter("value"));
        // Act – remove the filter before building the options
        WriteOptionsBuilder returned = builder.removeFieldFilter("hideValue");
        assertSame(builder, returned, "removeFieldFilter should return the same builder instance");
        WriteOptions opts = builder.build();
        // Assert – the accessor list must contain the “value” accessor (method accessor by default)
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for field 'value' not found"));
        assertTrue(valueAccessor.isMethod(), "After removing the field filter, the accessor for 'value' should be a method accessor");
    }

    @Test
    void removeNonExistingFieldFilterShouldBeNoOp() {
        // Arrange – builder with no filters
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act – attempt to remove a filter that was never added
        WriteOptionsBuilder returned = builder.removeFieldFilter("doesNotExist");
        assertSame(builder, returned, "removeFieldFilter should return the same builder even when filter is absent");
        // Build and verify normal behavior (method accessor should be present)
        WriteOptions opts = builder.build();
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        Accessor valueAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for field 'value' not found"));
        assertTrue(valueAccessor.isMethod(), "When no field filter is present, the accessor for 'value' should be a method accessor");
    }

    @Test
    void filterIsEffectiveWhenNotRemoved() {
        // Arrange – add a filter that excludes the field “value”
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("hideValue", new SimpleFieldFilter("value"));
        // Build without removing the filter
        WriteOptions opts = builder.build();
        // Assert – the accessor list must NOT contain the filtered field
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean containsValue = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(containsValue, "With the field filter in place, the accessor for 'value' should be filtered out");
    }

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

    @Test
    void removeNullFilterNameShouldThrowNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("someFilter", new SimpleFieldFilter("value"));
        // The underlying ConcurrentHashMap does not accept null keys, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> builder.removeFieldFilter(null), "Calling removeFieldFilter(null) should throw NullPointerException");
    }

    @Test
    void removeEmptyStringFilterNameWhenAbsentLeavesMapUnchanged() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("realFilter", new SimpleFieldFilter("value"));
        Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
        int sizeBefore = mapBefore.size();
        WriteOptionsBuilder returned = builder.removeFieldFilter("");
        assertSame(builder, returned, "removeFieldFilter should return the same builder instance");
        Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
        assertEquals(sizeBefore, mapAfter.size(), "Removing a non‑existent empty string key should not change map size");
        assertTrue(mapAfter.containsKey("realFilter"), "Existing filter should still be present after attempting to remove empty key");
    }

    @Test
    void removeEmptyStringFilterNameWhenPresentRemovesIt() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("", new SimpleFieldFilter("value"));
        Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
        assertTrue(mapBefore.containsKey(""), "Setup should contain an empty‑string filter");
        builder.removeFieldFilter("");
        Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
        assertFalse(mapAfter.containsKey(""), "Empty‑string filter should be removed");
    }

    @Test
    void removeOneOfMultipleFiltersLeavesOtherIntact() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("firstFilter", new SimpleFieldFilter("value")).addFieldFilter("secondFilter", new SimpleFieldFilter("nonexistent"));
        Map<String, FieldFilter> mapBefore = getFieldFiltersMap(builder);
        assertTrue(mapBefore.containsKey("firstFilter"));
        assertTrue(mapBefore.containsKey("secondFilter"));
        // Remove only the first filter
        builder.removeFieldFilter("firstFilter");
        Map<String, FieldFilter> mapAfter = getFieldFiltersMap(builder);
        assertFalse(mapAfter.containsKey("firstFilter"), "firstFilter should have been removed");
        assertTrue(mapAfter.containsKey("secondFilter"), "secondFilter should remain after removing firstFilter");
    }

    @Test
    void builderIdentityPreservedRegardlessOfFilterExistence() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("someFilter", new SimpleFieldFilter("value"));
        // Existing filter
        assertSame(builder, builder.removeFieldFilter("someFilter"), "removeFieldFilter should return the original builder when filter exists");
        // Non‑existing filter
        assertSame(builder, builder.removeFieldFilter("unknown"), "removeFieldFilter should return the original builder when filter does not exist");
    }
}
