package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and inject a named field filter via reflection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'fieldFilters' map inside WriteOptionsBuilder
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(builder);

        // Put a mock filter into the map with a known name
        String filterName = "myTestFilter";
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        fieldFilters.put(filterName, mockFilter);

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", fieldFilters.containsKey(filterName));

        // Act: invoke the method under test
        builder.removeFieldFilter(filterName);

        // Assert: the filter should have been removed from the internal map
        assertFalse("Filter should be removed after calling removeFieldFilter", fieldFilters.containsKey(filterName));
    }
}
