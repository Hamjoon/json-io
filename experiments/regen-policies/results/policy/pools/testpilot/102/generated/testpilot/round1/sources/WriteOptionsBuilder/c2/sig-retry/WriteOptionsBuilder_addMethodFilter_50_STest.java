package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a simple method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter now requires the target class and the method name
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // Act: add the filter under a specific name
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert: the builder returns itself for fluent usage
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores method filters
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        } catch (NoSuchFieldException e) {
            // Fallback to an alternative name used in older versions
            mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilterMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the map contains the expected entry
        assertNotNull("Internal methodFilters map should not be null", methodFilters);
        assertTrue("Method filter map should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, methodFilters.get("myFilter"));
    }
}
