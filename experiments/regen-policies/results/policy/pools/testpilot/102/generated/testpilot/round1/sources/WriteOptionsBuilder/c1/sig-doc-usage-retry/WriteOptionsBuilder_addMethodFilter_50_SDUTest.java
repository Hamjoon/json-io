package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDUTest {

    // Simple class with a method that could be filtered
    public static class Sample {
        public int getSecret() { return 42; }
        public int getValue() { return 1; }
    }

    @Test
    public void testAddMethodFilter() throws Exception {
        // Create a filter that excludes any method named "getSecret"
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                return "getSecret".equals(methodName);
            }
        };

        // Build the options and add the filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter("secretFilter", filter);

        // Verify fluent API returns the same builder instance
        assertSame("addMethodFilter should return the same builder for chaining", builder, returned);

        // Use reflection to obtain the internal map that stores method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // The map must contain the filter we just added
        assertNotNull("Internal methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'secretFilter'", methodFilters.containsKey("secretFilter"));
        assertSame("The stored filter should be the same instance that was added", filter, methodFilters.get("secretFilter"));

        // Additional sanity check: the filter works as expected
        assertTrue("Filter should exclude getSecret method", filter.filter(Sample.class, "getSecret"));
        assertFalse("Filter should not exclude getValue method", filter.filter(Sample.class, "getValue"));
    }
}
