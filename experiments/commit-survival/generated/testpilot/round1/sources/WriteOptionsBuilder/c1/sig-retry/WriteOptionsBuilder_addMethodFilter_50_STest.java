package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.util.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a simple method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter expects the target class and the method name
        MethodFilter filter = new NamedMethodFilter(Object.class, "someMethodName");

        // Act: add the filter under a specific name
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal map that stores method filters
        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(builder);

        // Verify that the map is not null and contains the expected entry
        assertNotNull("Internal methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added", filter, methodFilters.get("myFilter"));
    }
}
