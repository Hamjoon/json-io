package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Explicitly declare the parameter type to match the MethodFilter functional method
        MethodFilter filter = (Method method) -> true; // accept everything

        // Act: add the filter with a specific name
        builder.addMethodFilter("myFilter", filter);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a Map<String,MethodFilter> called 'methodFilters'
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert: the map contains the filter under the given name and the instance is the same
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("myFilter"));
    }
}
