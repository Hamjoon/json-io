package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new DefaultMethodFilter();
        builder.methodFilter("myFilter", filter);

        // Use reflection to obtain the internal map that stores method filters
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", methodFilters.containsKey("myFilter"));

        // Act – remove the filter
        WriteOptionsBuilder returned = builder.removeMethodFilter("myFilter");

        // Assert – the builder is returned (fluent API) and the filter is gone
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);
        assertFalse("Filter should be removed from the internal map", methodFilters.containsKey("myFilter"));

        // Act again – removing a non‑existent filter should be a no‑op and not throw
        builder.removeMethodFilter("myFilter");
        // The map should still not contain the key
        assertFalse("Removing a non‑existent filter should leave map unchanged", methodFilters.containsKey("myFilter"));
    }
}
