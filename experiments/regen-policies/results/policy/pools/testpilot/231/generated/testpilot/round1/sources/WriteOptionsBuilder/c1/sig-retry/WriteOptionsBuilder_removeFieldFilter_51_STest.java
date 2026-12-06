package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_STest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myEnumFilter";
        FieldFilter filter = new EnumFieldFilter();
        builder.addFieldFilter(filterName, filter);

        // Use reflection to obtain the internal map that stores the filters
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) internalMapField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", filterMap.containsKey(filterName));

        // Remove the filter using the method under test
        builder.removeFieldFilter(filterName);

        // Verify that the filter is no longer present
        assertFalse("Filter should be removed after removeFieldFilter call", filterMap.containsKey(filterName));
    }
}
