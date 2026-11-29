package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange
        final String filterName = "uniqueTestFilter_12345";
        final Class<?> targetClass = String.class;
        final String methodName = "length";

        // Use reflection to obtain the private static BASE_METHOD_FILTERS map
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMap = (Map<String, MethodFilter>) baseMapField.get(null);

        // Ensure the map does not already contain our test key
        assertFalse("Pre‑condition failed: map already contains the test key", baseMap.containsKey(filterName));

        // Act
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);

        // Assert that the map now contains the entry
        assertTrue("Map should contain the newly added filter", baseMap.containsKey(filterName));

        MethodFilter filter = baseMap.get(filterName);
        assertNotNull("Filter retrieved from map should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter (clazz and methodName)
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // NamedMethodFilter stores the class and method name in private fields; access them via reflection
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Object storedClass = clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", targetClass, storedClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        Object storedMethodName = methodField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", methodName, storedMethodName);

        // Clean‑up: remove the test entry so it does not affect other tests
        baseMap.remove(filterName);
        assertFalse("Cleanup failed: map should no longer contain the test key", baseMap.containsKey(filterName));
    }
}
