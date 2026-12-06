package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and register a method filter with a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new DefaultMethodFilter();          // any concrete MethodFilter
        String filterName = "myTestFilter";

        // The builder API provides addMethodFilter(String, MethodFilter)
        builder.addMethodFilter(filterName, filter);

        // Use reflection to obtain the internal map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the filter was indeed added
        assertTrue("Filter should be present after addition", methodFilters.containsKey(filterName));
        assertSame("Stored filter should be the same instance", filter, methodFilters.get(filterName));

        // Act – remove the filter by name
        builder.removeMethodFilter(filterName);

        // Assert – the internal map must no longer contain the filter
        assertFalse("Filter should be removed after removeMethodFilter()", methodFilters.containsKey(filterName));
    }
}
