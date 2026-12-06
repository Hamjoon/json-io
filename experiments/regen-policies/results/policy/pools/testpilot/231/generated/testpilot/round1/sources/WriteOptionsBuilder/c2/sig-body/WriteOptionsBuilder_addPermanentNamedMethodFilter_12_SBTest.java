package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange: ensure the test key is not present
        String testKey = "testFilter";
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) mapField.get(null);
        baseFilters.remove(testKey); // clean any previous state

        // Act: add a permanent named method filter
        WriteOptionsBuilder.addPermanentNamedMethodFilter(testKey, String.class, "length");

        // Assert: the map now contains the expected filter
        assertTrue("BASE_METHOD_FILTERS should contain the new key", baseFilters.containsKey(testKey));
        MethodFilter filter = baseFilters.get(testKey);
        assertNotNull("Filter should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Use reflection to verify the internal state of NamedMethodFilter
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should be String.class", String.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should be 'length'", "length", storedMethodName);

        // Clean up: remove the test entry to avoid side‑effects for other tests
        baseFilters.remove(testKey);
    }
}
