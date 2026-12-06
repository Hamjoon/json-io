package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", mockFilter);

        // Use reflection to obtain the internal map that stores field filters.
        // The exact field name may change between library versions, so we locate
        // the first field of type Map<String, FieldFilter> dynamically.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Additional safety: check generic type via name (optional)
                // but we accept the first Map we encounter.
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal fieldFilters map via reflection", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", fieldFilters.containsKey("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter is no longer present
        assertFalse("Filter should be removed after calling removeFieldFilter", fieldFilters.containsKey("myFilter"));
    }
}
