package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SBDTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Access the private static BASE_METHOD_FILTERS map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for the test key
        final String testKey = "dummyTestFilter";
        baseMethodFilters.remove(testKey);

        // Insert a dummy filter under a known name
        MethodFilter dummyFilter = new MethodFilter() {
            @Override
            public boolean include(Method method) {
                return false;
            }
        };
        baseMethodFilters.put(testKey, dummyFilter);

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", baseMethodFilters.containsKey(testKey));

        // Invoke the method under test
        WriteOptionsBuilder.removePermanentMethodFilter(testKey);

        // Verify the filter has been removed
        assertFalse("Filter should have been removed", baseMethodFilters.containsKey(testKey));
    }
}
