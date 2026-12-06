package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_STest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myFilter";
        Class<?> targetClass = String.class;
        String methodName = "length";

        // Act
        builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // The WriteOptionsBuilder does not expose its internal map directly.
        // Instead we obtain a WriteOptions instance (the immutable view) and
        // retrieve the map from there via the public getter.
        WriteOptions options = builder.build();

        // The WriteOptions class provides a getter for the method‑filter map.
        Map<String, MethodFilter> methodFilters = options.getMethodFilters();

        // Assert that the map contains the newly added filter
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey(filterName));

        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Use reflection to verify the internal state of the NamedMethodFilter
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Verify stored class
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", targetClass, storedClass);

        // Verify stored method name
        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", methodName, storedMethodName);

        // Verify that an accessor was created (non‑null)
        Field accessorField = NamedMethodFilter.class.getDeclaredField("accessor");
        accessorField.setAccessible(true);
        Object accessor = accessorField.get(namedFilter);
        assertNotNull("Accessor should have been created for the method", accessor);
    }
}
