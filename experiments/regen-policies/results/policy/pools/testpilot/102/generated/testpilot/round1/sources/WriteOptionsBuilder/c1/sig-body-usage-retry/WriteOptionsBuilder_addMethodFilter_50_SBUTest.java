package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that excludes nothing
        // The MethodFilter interface expects two parameters (Method, Object), so we provide both.
        MethodFilter filter = (method, target) -> false;   // never exclude

        // Act – add the filter to the builder and build the WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("myFilter", filter);
        // The builder returns a WriteOptions object via build()
        Object writeOptions = builder.build();   // WriteOptions is package‑private, use Object

        // Use reflection to obtain the private 'methodFilters' map from WriteOptions
        Field methodFiltersField = writeOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(writeOptions);

        // Assert – the map contains the filter under the correct name and the instance is the same
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("myFilter"));
    }
}
