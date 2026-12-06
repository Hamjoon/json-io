package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_SBTest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a named method filter
        WriteOptionsBuilder returned = builder.addNamedMethodFilter("myFilter", String.class, "length");

        // Assert – the builder returns itself (fluent API)
        assertSame("addNamedMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, there is a Map<String, MethodFilter> called 'methodFilters'
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // The map must contain the filter we added
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));

        // The filter instance must be a NamedMethodFilter
        MethodFilter filter = methodFilters.get("myFilter");
        assertNotNull("Filter retrieved from map must not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Verify that the NamedMethodFilter holds the correct class and method name
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // NamedMethodFilter stores the target class and method name in private fields.
        // Access them via reflection.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should be String.class", String.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should be 'length'", "length", storedMethodName);
    }
}
