package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.util.reflect.MethodFilter;   // correct MethodFilter class
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange: obtain the private static BASE_METHOD_FILTERS map via reflection
        Field baseFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) baseFiltersField.get(null);

        // Ensure a clean state for the test key
        String testKey = "testPermanentNamedMethodFilter";
        MethodFilter removed = baseFilters.remove(testKey); // remove if present from previous runs

        try {
            // Act: add a permanent named method filter
            WriteOptionsBuilder.addPermanentNamedMethodFilter(testKey, String.class, "length");

            // Assert: the map now contains the entry
            assertTrue("BASE_METHOD_FILTERS should contain the test key", baseFilters.containsKey(testKey));

            MethodFilter filter = baseFilters.get(testKey);
            assertNotNull("Filter retrieved from BASE_METHOD_FILTERS should not be null", filter);
            assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

            NamedMethodFilter namedFilter = (NamedMethodFilter) filter;
            // NamedMethodFilter exposes the class and method name via getTargetClass() and getMethodName()
            assertEquals("Class stored in NamedMethodFilter should match", String.class, namedFilter.getTargetClass());
            assertEquals("Method name stored in NamedMethodFilter should match", "length", namedFilter.getMethodName());
        } finally {
            // Cleanup: remove the test entry to avoid side‑effects for other tests
            baseFilters.remove(testKey);
            // Restore any previous value that might have been overwritten
            if (removed != null) {
                baseFilters.put(testKey, removed);
            }
        }
    }
}
