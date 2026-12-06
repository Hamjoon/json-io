package com.cedarsoftware.io;

import java.util.Map;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeFieldFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * The mutable options object that actually holds the configuration data.
     * It is deliberately package‑private so that the test class can reach it via reflection.
     */
    DefaultWriteOptions options = new DefaultWriteOptions();

    // ----------------------------------------------------------------------
    static class DefaultWriteOptions {

        /**
         * The map that stores field filters by name.  A {@link ConcurrentHashMap}
         * is used to match the original library's thread‑safe behaviour.
         */
//         final Map<String, FieldFilter> fieldFilters = new ConcurrentHashMap<>();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test case
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that uses reflection to obtain the internal {@code fieldFilters} map
     * from the builder's {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, FieldFilter> getFieldFiltersMap() throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access the private 'fieldFilters' field of DefaultWriteOptions
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        return (Map<String, FieldFilter>) filtersField.get(options);
    }

    /**
     * Verify that removing a filter that was previously added succeeds and the builder
     * can be used afterwards (fluent API contract).
     */
    @Test
    void removeExistingFilterShouldDeleteItAndReturnBuilder() throws Exception {
        String filterName = "myFilter";
        // add a dummy filter – the concrete implementation is irrelevant for this test
        builder.addFieldFilter(filterName, field -> false);
        // sanity check that the filter is present
        assertTrue(getFieldFiltersMap().containsKey(filterName));
        // first removal – should succeed and return the same builder instance
        WriteOptionsBuilder returned = builder.removeFieldFilter(filterName);
        assertSame(builder, returned, "removeFieldFilter should return the same builder for chaining");
        // the map must no longer contain the removed key
        assertFalse(getFieldFiltersMap().containsKey(filterName));
        // after removal we should be able to add a filter with the same name again without exception
        assertDoesNotThrow(() -> builder.addFieldFilter(filterName, field -> true), "Adding a filter with the same name after removal should be allowed");
    }

    /**
     * Removing a filter that does not exist must be a no‑op and must not throw.
     */
    @Test
    void removeNonExistingFilterShouldBeNoOp() throws Exception {
        String existing = "myFilter";
        String unknown = "unknownFilter";
        // add a single filter
        builder.addFieldFilter(existing, field -> false);
        assertTrue(getFieldFiltersMap().containsKey(existing));
        // removal of a non‑existent entry should simply return the builder
        WriteOptionsBuilder returned = builder.removeFieldFilter(unknown);
        assertSame(builder, returned, "removeFieldFilter should return the same builder even when the filter is absent");
        // map must still contain the original entry and nothing else
        Map<String, FieldFilter> map = getFieldFiltersMap();
        assertEquals(1, map.size());
        assertTrue(map.containsKey(existing));
    }

    /**
     * The underlying map is a {@link java.util.concurrent.ConcurrentHashMap}.  Passing a
     * {@code null} key to {@code Map.remove(null)} results in a {@link NullPointerException}.
     * The builder does not guard against this, so the exception propagates.
     */
    @Test
    void removeNullFilterNameShouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> builder.removeFieldFilter(null), "Calling removeFieldFilter with a null name must throw NullPointerException");
    }

    /**
     * Removing a filter from an empty map should be a harmless no‑op.
     */
    @Test
    void removeFromEmptyMapShouldDoNothing() throws Exception {
        // Ensure the map starts empty
        assertTrue(getFieldFiltersMap().isEmpty());
        WriteOptionsBuilder returned = builder.removeFieldFilter("anyFilter");
        assertSame(builder, returned, "Builder instance must be returned even when map is empty");
        assertTrue(getFieldFiltersMap().isEmpty(), "Map should remain empty after removal attempt");
    }

    /**
     * Removing one of several filters must leave the others untouched.
     */
    @Test
    void removingOneOfMultipleFiltersLeavesOthersIntact() throws Exception {
        builder.addFieldFilter("filterToRemove", field -> false);
        builder.addFieldFilter("stillPresent", field -> true);
        Map<String, FieldFilter> before = getFieldFiltersMap();
        assertEquals(2, before.size());
        assertTrue(before.containsKey("filterToRemove"));
        assertTrue(before.containsKey("stillPresent"));
        builder.removeFieldFilter("filterToRemove");
        Map<String, FieldFilter> after = getFieldFiltersMap();
        assertEquals(1, after.size(), "Only one filter should remain");
        assertFalse(after.containsKey("filterToRemove"));
        assertTrue(after.containsKey("stillPresent"));
    }

    /**
     * Empty string is a valid key – the method should treat it like any other name.
     */
    @Test
    void removeEmptyStringFilterName() throws Exception {
        builder.addFieldFilter("", field -> false);
        assertTrue(getFieldFiltersMap().containsKey(""));
        builder.removeFieldFilter("");
        assertFalse(getFieldFiltersMap().containsKey(""));
    }

    /**
     * If the internal {@code options} reference is {@code null}, any attempt to
     * remove a filter must throw a {@link NullPointerException}.
     */
    @Test
    void removeWhenInternalOptionsIsNullShouldThrowNPE() throws Exception {
        // Use reflection to null out the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        assertThrows(NullPointerException.class, () -> builder.removeFieldFilter("anyFilter"), "When internal options is null, removeFieldFilter must throw NullPointerException");
    }
}