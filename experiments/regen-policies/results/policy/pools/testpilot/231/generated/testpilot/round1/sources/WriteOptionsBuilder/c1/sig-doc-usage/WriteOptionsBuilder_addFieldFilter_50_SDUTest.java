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

        // Use reflection to inspect the private field that stores the filters
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(builder);

        // Verify that the map contains the added filter under the correct name
        assertTrue("Field filter map should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added", mockFilter, fieldFilters.get(filterName));
    }
}
