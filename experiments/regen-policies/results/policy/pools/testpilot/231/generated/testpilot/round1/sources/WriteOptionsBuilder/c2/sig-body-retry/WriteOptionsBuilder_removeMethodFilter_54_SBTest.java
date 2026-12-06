package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SBTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myTestFilter";

        // NamedMethodFilter expects the target class and the method name.
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");
        builder.addMethodFilter(filterName, filter);

        // Use reflection to obtain the internal methodFilters map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify the filter was added
        assertTrue("Filter should be present after addition", methodFilters.containsKey(filterName));

        // Act: remove the filter using the method under test
        WriteOptionsBuilder returned = builder.removeMethodFilter(filterName);

        // Assert: the same builder instance is returned (fluent API)
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);

        // Verify the filter is no longer present
        assertFalse("Filter should be removed after calling removeMethodFilter", methodFilters.containsKey(filterName));
    }
}
