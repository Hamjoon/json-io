package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_SBDTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange
        final String filterName = "unitTestFilter";
        final Class<?> targetClass = String.class;
        final String methodName = "length";

        // Act
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);

        // Access the internal map that stores the permanent method filters
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        try {
            // Assert that the filter was added
            assertTrue("BASE_METHOD_FILTERS should contain the new filter", baseMethodFilters.containsKey(filterName));

            MethodFilter filter = baseMethodFilters.get(filterName);
            assertNotNull("Filter instance should not be null", filter);
            assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

            // Verify that the filter matches the intended method
            Method lengthMethod = String.class.getMethod("length");
            assertTrue("NamedMethodFilter should accept the specified method",
                    filter.filter(lengthMethod));

            // Verify that the filter rejects a different method
            Method charAtMethod = String.class.getMethod("charAt", int.class);
            assertFalse("NamedMethodFilter should reject other methods",
                    filter.filter(charAtMethod));
        } finally {
            // Clean up: remove the test entry so it does not affect other tests
            baseMethodFilters.remove(filterName);
        }
    }
}
