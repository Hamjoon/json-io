package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – a simple MethodFilter that excludes nothing (always returns false)
        // The MethodFilter interface expects two parameters (Method and the target object),
        // so we provide a lambda that matches that signature.
        MethodFilter filter = (method, target) -> false;

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert – the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the map contains the filter under the correct name
        assertNotNull("Internal methodFilters map should not be null", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, filterMap.get("myFilter"));
    }
}
