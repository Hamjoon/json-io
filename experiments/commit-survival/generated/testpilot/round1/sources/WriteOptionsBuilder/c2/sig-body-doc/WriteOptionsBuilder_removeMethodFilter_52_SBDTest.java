package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and inject a named filter into its internal map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'methodFilters' field via reflection
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) filtersField.get(builder);

        // Ensure the map is initially empty (or at least does not contain our test key)
        assertFalse("Pre‑condition failed: map already contains test key", methodFilters.containsKey("testFilter"));

        // Insert a dummy filter with a known name
        MethodFilter dummyFilter = new DefaultMethodFilter();
        methodFilters.put("testFilter", dummyFilter);
        assertTrue("Failed to insert dummy filter", methodFilters.containsKey("testFilter"));

        // Act: invoke the method under test
        builder.removeMethodFilter("testFilter");

        // Assert: the filter should have been removed from the internal map
        assertFalse("Filter was not removed", methodFilters.containsKey("testFilter"));
    }
}
