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
        // Arrange – create a builder and two distinct filters
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter firstFilter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                // do not exclude anything
                return false;
            }
        };

        MethodFilter secondFilter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                // exclude everything
                return true;
            }
        };

        // Act – add the first filter
        builder.addMethodFilter("myFilter", firstFilter);

        // Use reflection to reach the private WriteOptions instance and its methodFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert – the map contains the first filter under the given name
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the first filter", firstFilter, methodFilters.get("myFilter"));
        assertEquals("There should be exactly one filter stored", 1, methodFilters.size());

        // Act – add a second filter with the same name (should replace the first)
        builder.addMethodFilter("myFilter", secondFilter);

        // No need to re‑fetch the map; the same instance is used
        assertEquals("Replacing filter should not change map size", 1, methodFilters.size());
        assertSame("Stored filter should now be the second filter", secondFilter, methodFilters.get("myFilter"));
    }
}
