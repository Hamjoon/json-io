package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_STest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a named method filter for java.lang.String.toString()
        String filterName = "myStringToStringFilter";
        Class<?> targetClass = String.class;
        String methodName = "toString";
        builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // Use reflection to obtain the internal map that stores method filters.
        // The field name in WriteOptionsBuilder is "methodFilters" (a Map<String, MethodFilter>).
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> methodFilters = (Map<String, Object>) mapField.get(builder);

        // Assert that the map now contains our filter under the given name.
        assertTrue("Method filter map should contain the added filter name", methodFilters.containsKey(filterName));

        // Retrieve the filter object and verify its type.
        Object filterObj = methodFilters.get(filterName);
        assertNotNull("Filter object should not be null", filterObj);
        assertTrue("Filter should be an instance of NamedMethodFilter", filterObj instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter (target class and method name).
        NamedMethodFilter namedFilter = (NamedMethodFilter) filterObj;

        // The NamedMethodFilter stores the target class and method name in private fields.
        // Access them via reflection.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", targetClass, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", methodName, storedMethodName);
    }
}
