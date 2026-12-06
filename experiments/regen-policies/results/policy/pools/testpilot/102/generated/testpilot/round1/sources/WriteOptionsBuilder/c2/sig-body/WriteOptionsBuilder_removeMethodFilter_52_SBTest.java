package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new DefaultMethodFilter();
        builder.addMethodFilter("myFilter", filter);

        // Use reflection to obtain the internal methodFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the filter was added
        assertTrue("Filter should be present before removal", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance", filter, methodFilters.get("myFilter"));

        // Act: remove the filter
        builder.removeMethodFilter("myFilter");

        // Assert: the filter is no longer present
        assertFalse("Filter should be removed", methodFilters.containsKey("myFilter"));

        // Removing a non‑existent filter should be a no‑op and not throw
        builder.removeMethodFilter("nonExistent");
        // map size should remain unchanged (still zero)
        assertEquals("Method filter map should be empty after removing non‑existent key", 0, methodFilters.size());
    }
}
