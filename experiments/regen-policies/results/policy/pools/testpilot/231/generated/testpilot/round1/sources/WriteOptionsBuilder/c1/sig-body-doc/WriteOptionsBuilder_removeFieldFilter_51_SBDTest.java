package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myTestFilter";
        EnumFieldFilter filter = new EnumFieldFilter(); // any concrete FieldFilter implementation
        builder.addFieldFilter(filterName, filter);

        // Use reflection to obtain the internal map that stores the filters
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> fieldFiltersMap = (Map<String, ?>) fieldFiltersField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", fieldFiltersMap.containsKey(filterName));

        // Act – remove the filter by name
        builder.removeFieldFilter(filterName);

        // Assert – the filter should no longer be present
        assertFalse("Filter should be removed after calling removeFieldFilter", fieldFiltersMap.containsKey(filterName));

        // Removing a non‑existent filter should be a no‑op and not throw an exception
        builder.removeFieldFilter("nonExistentFilter");
        // No exception means the test passes for this part
    }
}
