package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // Inside the options object there is a private Map<String, FieldFilter>
        // called 'fieldFilters'.  Grab it so we can inspect its contents.
        // -----------------------------------------------------------------
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) filtersField.get(options);

        // -----------------------------------------------------------------
        // Insert a mock filter under a known name and verify it is present.
        // -----------------------------------------------------------------
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        fieldFilters.put("myFilter", mockFilter);
        assertTrue("Filter should be present before removal", fieldFilters.containsKey("myFilter"));

        // -----------------------------------------------------------------
        // Call the method under test.
        // -----------------------------------------------------------------
        builder.removeFieldFilter("myFilter");

        // -----------------------------------------------------------------
        // The filter should no longer be in the map.
        // -----------------------------------------------------------------
        assertFalse("Filter should have been removed", fieldFilters.containsKey("myFilter"));
    }
}
