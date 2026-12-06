package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myTestFilter";
        FieldFilter filter = new StaticFieldFilter();
        builder.addFieldFilter(filterName, filter);

        // Use reflection to obtain the internal map of field filters
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", fieldFilters.containsKey(filterName));

        // Act: remove the filter using the method under test
        WriteOptionsBuilder returnedBuilder = builder.removeFieldFilter(filterName);

        // Assert: the same builder instance is returned (fluent API)
        assertSame("removeFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Verify that the filter is no longer present
        assertFalse("Filter should be removed after calling removeFieldFilter", fieldFilters.containsKey(filterName));

        // Also verify that removing a non‑existent filter does not throw and leaves the map unchanged
        returnedBuilder.removeFieldFilter("nonExistentFilter");
        // No exception means the test passes; map should still be empty
        assertTrue("Map should remain empty after attempting to remove a non‑existent filter", fieldFilters.isEmpty());
    }
}
