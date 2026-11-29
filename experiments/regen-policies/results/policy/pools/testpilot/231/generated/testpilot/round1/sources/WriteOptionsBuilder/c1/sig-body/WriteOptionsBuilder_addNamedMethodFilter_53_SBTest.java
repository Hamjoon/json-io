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
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myFilter";
        Class<?> targetClass = String.class;
        String methodName = "length";

        // Act
        builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // -------------------------------------------------
        // Use reflection to reach the private 'options' field
        // -------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object holds a Map<String,MethodFilter> called 'methodFilters'
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map contains the expected entry
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey(filterName));

        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -------------------------------------------------
        // Verify the internal state of the NamedMethodFilter
        // -------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // NamedMethodFilter stores the target class and method name in private fields.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> actualClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("The stored class should match the one supplied", targetClass, actualClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String actualMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("The stored method name should match the one supplied", methodName, actualMethodName);
    }
}
