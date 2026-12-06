package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a fresh builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself for chaining
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that actually holds the filters
        WriteOptions options = builder.build();

        // Use reflection to inspect the private field that stores the filters inside WriteOptions
        Field filtersField = WriteOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) filtersField.get(options);

        // Verify that the map now contains the filter under the correct name
        assertNotNull("Internal filter map should not be null after adding a filter", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", mockFilter, filterMap.get("myFilter"));
    }
}
