package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange: ensure the map does not already contain our test key
        String testKey = "testPermanentNamedMethodFilter";

        // Use reflection to obtain the private static BASE_METHOD_FILTERS map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> baseMethodFilters = (Map<String, Object>) mapField.get(null);

        // Remove the key if it somehow already exists to keep the test isolated
        Object previous = baseMethodFilters.remove(testKey);

        try {
            // Act: add a permanent named method filter
            WriteOptionsBuilder.addPermanentNamedMethodFilter(testKey, String.class, "length");

            // Assert: the map now contains an entry with the expected NamedMethodFilter
            assertTrue("BASE_METHOD_FILTERS should contain the test key", baseMethodFilters.containsKey(testKey));
            Object filterObj = baseMethodFilters.get(testKey);
            assertNotNull("Filter object should not be null", filterObj);
            assertTrue("Filter should be an instance of NamedMethodFilter", filterObj instanceof NamedMethodFilter);

            NamedMethodFilter filter = (NamedMethodFilter) filterObj;

            // Use reflection to read the private fields of NamedMethodFilter
            Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            Class<?> filterClass = (Class<?>) clazzField.get(filter);
            assertEquals("Filter class should be String.class", String.class, filterClass);

            Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
            methodNameField.setAccessible(true);
            String methodName = (String) methodNameField.get(filter);
            assertEquals("Filter method name should be 'length'", "length", methodName);
        } finally {
            // Cleanup: restore original state to avoid side‑effects for other tests
            if (previous != null) {
                baseMethodFilters.put(testKey, previous);
            } else {
                baseMethodFilters.remove(testKey);
            }
        }
    }
}
