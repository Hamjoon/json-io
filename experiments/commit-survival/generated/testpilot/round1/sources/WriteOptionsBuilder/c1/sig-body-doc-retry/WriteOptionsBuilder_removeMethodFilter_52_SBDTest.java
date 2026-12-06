package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter now requires the target class and the pattern
        MethodFilter filter = new NamedMethodFilter(Object.class, "get*");
        builder.methodFilter("testFilter", filter); // add the filter with a name

        // Use reflection to obtain the internal methodFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify the filter was added
        assertTrue("Filter should be present before removal", methodFilters.containsKey("testFilter"));

        // Act: remove the filter
        WriteOptionsBuilder returned = builder.removeMethodFilter("testFilter");

        // Assert: the same builder instance is returned (fluent API)
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);

        // Verify the filter is no longer present
        assertFalse("Filter should be removed", methodFilters.containsKey("testFilter"));

        // Removing a non‑existent filter should be a no‑op and not throw
        builder.removeMethodFilter("nonExistent");
        // No exception means the test passes for this scenario
    }
}
