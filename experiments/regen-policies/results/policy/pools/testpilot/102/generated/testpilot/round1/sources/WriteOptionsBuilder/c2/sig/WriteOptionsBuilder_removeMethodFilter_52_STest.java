package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and register a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new NamedMethodFilter("toString");
        builder.addMethodFilter("myTestFilter", filter);

        // Use reflection to obtain the internal map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", filterMap.containsKey("myTestFilter"));
        assertSame("Stored filter should be the one we added", filter, filterMap.get("myTestFilter"));

        // Act – remove the filter by name
        builder.removeMethodFilter("myTestFilter");

        // Assert – the filter map no longer contains the entry
        assertFalse("Filter should be removed after calling removeMethodFilter", filterMap.containsKey("myTestFilter"));
    }
}
