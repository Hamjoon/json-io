package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the internal BASE_METHOD_FILTERS map via reflection
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for the key we will use
        baseFilters.remove("testFilter");

        // -----------------------------------------------------------------
        // Act – add a permanent named method filter
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testFilter", String.class, "length");

        // -----------------------------------------------------------------
        // Assert – the map now contains the expected entry
        // -----------------------------------------------------------------
        assertTrue("BASE_METHOD_FILTERS should contain the new key", baseFilters.containsKey("testFilter"));

        MethodFilter filter = baseFilters.get("testFilter");
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Use reflection to inspect the private fields of NamedMethodFilter
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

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
