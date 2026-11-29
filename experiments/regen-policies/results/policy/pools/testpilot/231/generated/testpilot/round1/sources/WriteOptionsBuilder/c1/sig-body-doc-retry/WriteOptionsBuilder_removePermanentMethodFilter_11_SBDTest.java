package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.MethodFilter;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SBDTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Obtain the private static BASE_METHOD_FILTERS map via reflection
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) field.get(null);

        // Ensure the map is not null
        assertNotNull("BASE_METHOD_FILTERS should be initialized", baseMethodFilters);

        // Insert a dummy filter entry
        String dummyName = "dummyFilterForTest";
        MethodFilter dummyFilter = (method, target) -> true; // simple lambda implementation
        baseMethodFilters.put(dummyName, dummyFilter);

        // Verify the dummy entry is present before removal
        assertTrue("Dummy filter should be present before removal",
                baseMethodFilters.containsKey(dummyName));

        // Call the method under test
        WriteOptionsBuilder.removePermanentMethodFilter(dummyName);

        // Verify the dummy entry has been removed
        assertFalse("Dummy filter should be removed after calling removePermanentMethodFilter",
                baseMethodFilters.containsKey(dummyName));
    }
}
