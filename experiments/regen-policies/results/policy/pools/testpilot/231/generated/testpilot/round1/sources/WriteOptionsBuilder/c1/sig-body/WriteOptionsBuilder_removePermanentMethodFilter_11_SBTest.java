package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SBTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Access the private static map that stores permanent method filters
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) field.get(null);
        assertNotNull("BASE_METHOD_FILTERS map should exist", baseFilters);

        String testName = "tempFilterForTest_12345";

        // Ensure a clean state for this test
        baseFilters.remove(testName);

        // Add a permanent filter using the public API
        WriteOptionsBuilder.addPermanentMethodFilter(testName, new DefaultMethodFilter());
        assertTrue("Filter should be present after addition", baseFilters.containsKey(testName));

        // Remove the filter using the method under test
        WriteOptionsBuilder.removePermanentMethodFilter(testName);
        assertFalse("Filter should be removed after calling removePermanentMethodFilter", baseFilters.containsKey(testName));
    }
}
