package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a fresh builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addMethodFilter(filterName, mockFilter);

        // Assert: the returned builder is the same instance (fluent)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that actually holds the filters
        WriteOptions options = builder.build();

        // Use reflection to inspect the private 'methodFilters' map inside WriteOptions
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map now contains exactly one entry with the expected key and value
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertEquals("methodFilters map should contain exactly one entry", 1, methodFilters.size());
        assertTrue("methodFilters should contain the filter name", methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same mock that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
