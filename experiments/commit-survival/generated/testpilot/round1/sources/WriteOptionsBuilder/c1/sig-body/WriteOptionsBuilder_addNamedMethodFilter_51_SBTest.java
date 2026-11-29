package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SBTest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.addNamedMethodFilter("myFilter", String.class, "length");

        // Verify fluent return
        assertSame("addNamedMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should contain a Map<String, MethodFilter> called 'methodFilters'
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> methodFilters = (Map<String, Object>) methodFiltersField.get(options);

        // The map must contain our filter under the given name
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey("myFilter"));

        Object filterObj = methodFilters.get("myFilter");
        assertNotNull("Filter object should not be null", filterObj);
        assertTrue("Filter should be an instance of NamedMethodFilter", filterObj instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter (class and method name)
        NamedMethodFilter namedFilter = (NamedMethodFilter) filterObj;

        // Access private fields of NamedMethodFilter
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", String.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", "length", storedMethodName);
    }
}
