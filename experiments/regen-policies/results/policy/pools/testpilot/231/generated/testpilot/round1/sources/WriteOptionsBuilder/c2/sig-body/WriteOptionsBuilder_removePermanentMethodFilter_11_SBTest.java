package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SBTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Access the private static BASE_METHOD_FILTERS map via reflection
        Field baseFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) baseFiltersField.get(null);

        // Ensure the map is not null
        assertNotNull("BASE_METHOD_FILTERS should not be null", baseFilters);

        // Use a unique key for the test
        String testKey = "uniqueTestFilterKey";

        // Insert a dummy filter into the map
        MethodFilter dummyFilter = new MethodFilter() {
            @Override
            public boolean accept(java.lang.reflect.Method method) {
                return false;
            }
        };
        baseFilters.put(testKey, dummyFilter);

        // Verify the filter was added
        assertTrue("Filter should be present before removal", baseFilters.containsKey(testKey));

        // Call the method under test
        WriteOptionsBuilder.removePermanentMethodFilter(testKey);

        // Verify the filter was removed
        assertFalse("Filter should be removed after calling removePermanentMethodFilter", baseFilters.containsKey(testKey));

        // Clean up: ensure the map does not retain the test key in case of test failure
        baseFilters.remove(testKey);
    }
}
