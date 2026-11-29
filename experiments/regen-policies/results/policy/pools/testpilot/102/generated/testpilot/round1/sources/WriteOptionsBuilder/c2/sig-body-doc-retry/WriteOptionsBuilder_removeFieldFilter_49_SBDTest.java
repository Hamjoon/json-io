package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("myFilter", new StaticFieldFilter());

        // Use reflection to obtain the internal map that stores the filters
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field filterMapField = options.getClass().getDeclaredField("fieldFilters");
        filterMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) filterMapField.get(options);

        // Verify that the filter was added
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("myFilter"));

        // Remove the filter using the method under test
        builder.removeFieldFilter("myFilter");

        // Verify that the filter has been removed from the internal map
        assertFalse("Filter map should no longer contain the removed filter", filterMap.containsKey("myFilter"));
    }
}
