package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert: the returned builder is the same instance (fluent)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the internal map of filters lives there,
        // not directly in the builder (different library versions store it in WriteOptions).
        WriteOptions options = builder.build();

        // Use reflection to inspect the private field that stores the filters inside WriteOptions
        Field filtersField = WriteOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) filtersField.get(options);

        // Verify that the map contains the filter under the correct name
        assertNotNull("Internal filter map should not be null", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey(filterName));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, filterMap.get(filterName));
    }
}
