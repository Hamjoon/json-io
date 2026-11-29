package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_STest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a named method filter for java.lang.String.toString()
        String filterName = "myStringToStringFilter";
        builder.addNamedMethodFilter(filterName, String.class, "toString");

        // Use reflection to obtain the internal map that holds method filters.
        // The field name in WriteOptionsBuilder is "methodFilters".
        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(builder);

        // Assert: the map contains the newly added filter under the correct name
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the filter name", methodFilters.containsKey(filterName));

        // Retrieve the filter and verify its type and internal state
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull("Filter retrieved from map should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Cast to NamedMethodFilter to inspect its fields
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Verify that the filter holds the correct class and method name.
        // NamedMethodFilter stores these values in private fields; use reflection to read them.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", String.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", "toString", storedMethodName);
    }
}
