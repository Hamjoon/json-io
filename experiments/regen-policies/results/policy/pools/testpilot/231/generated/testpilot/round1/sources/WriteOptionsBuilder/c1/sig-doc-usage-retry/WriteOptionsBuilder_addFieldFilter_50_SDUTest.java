package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "my-filter";

        // Act: add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter(filterName, mockFilter);

        // Assert: the builder instance is returned (fluent API)
        assertNotNull("Builder should not be null", builder);

        // Use reflection to locate the private Map that stores the filters.
        // The exact field name may change across versions, so we look for the first
        // field of type Map in the class.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate a Map field inside WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);
        assertNotNull("The internal field filter map should not be null", fieldFilters);

        // Verify that the map contains the added filter under the correct name
        assertTrue("Field filter map should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get(filterName));
    }
}
