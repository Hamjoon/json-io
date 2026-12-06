package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_SBDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static BASE_METHOD_FILTERS map via reflection
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMap = (Map<String, MethodFilter>) baseMapField.get(null);

        // Preserve any existing entry for the test key so we can restore it later
        final String testKey = "myTestPermanentFilter";
        MethodFilter original = baseMap.get(testKey);

        // Ensure the map does not already contain our test key
        baseMap.remove(testKey);
        assertFalse("Pre‑condition failed: map already contains test key", baseMap.containsKey(testKey));

        // Create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Call the method under test
        WriteOptionsBuilder.addPermanentMethodFilter(testKey, mockFilter);

        // Verify that the filter was added to the static map
        assertTrue("BASE_METHOD_FILTERS should contain the new key after addPermanentMethodFilter",
                baseMap.containsKey(testKey));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, baseMap.get(testKey));

        // Clean‑up: restore original state
        if (original != null) {
            baseMap.put(testKey, original);
        } else {
            baseMap.remove(testKey);
        }
    }
}
