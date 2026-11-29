package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_SBDTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange – unique name and a known method on a known class
        final String filterName = "unitTestFilter_" + System.nanoTime();
        final Class<?> targetClass = String.class;          // java.lang.String has a no‑arg method "length"
        final String methodName = "length";

        // Act – invoke the static method under test
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);

        // Use reflection to obtain the internal map that stores permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> baseMethodFilters = (Map<String, Object>) mapField.get(null);

        try {
            // Assert – the map now contains the entry we added
            assertTrue("BASE_METHOD_FILTERS should contain the new filter name", baseMethodFilters.containsKey(filterName));

            Object filterObj = baseMethodFilters.get(filterName);
            assertNotNull("Filter object should not be null", filterObj);
            assertTrue("Filter should be an instance of NamedMethodFilter", filterObj instanceof NamedMethodFilter);

            // Verify the internal state of the NamedMethodFilter (class and method name)
            NamedMethodFilter namedFilter = (NamedMethodFilter) filterObj;

            // NamedMethodFilter stores the target class and method name in private fields.
            // Access them via reflection.
            Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
            assertEquals("Stored class should match the one supplied", targetClass, storedClass);

            Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
            methodField.setAccessible(true);
            String storedMethodName = (String) methodField.get(namedFilter);
            assertEquals("Stored method name should match the one supplied", methodName, storedMethodName);
        } finally {
            // Clean‑up – remove the test entry so it does not affect other tests
            baseMethodFilters.remove(filterName);
        }
    }
}
