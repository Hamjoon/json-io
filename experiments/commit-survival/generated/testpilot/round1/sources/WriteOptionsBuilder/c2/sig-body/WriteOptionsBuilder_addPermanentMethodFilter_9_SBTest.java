package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_SBTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static map that stores the permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for the key we will use
        final String testKey = "testKey";
        baseMethodFilters.remove(testKey);
        assertFalse("Map should not contain the test key before adding", baseMethodFilters.containsKey(testKey));

        // Create a mock MethodFilter and add it
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter(testKey, mockFilter);

        // Verify that the map now contains the entry and that the stored filter is the same instance
        assertTrue("Map should contain the test key after adding", baseMethodFilters.containsKey(testKey));
        assertSame("Stored filter should be the same instance that was added", mockFilter, baseMethodFilters.get(testKey));

        // Add a different filter under the same key to verify that it overwrites the previous one
        MethodFilter anotherFilter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter(testKey, anotherFilter);
        assertSame("Stored filter should be replaced by the new filter", anotherFilter, baseMethodFilters.get(testKey));

        // Clean up to avoid side‑effects for other tests
        baseMethodFilters.remove(testKey);
        assertFalse("Map should be clean after removal", baseMethodFilters.containsKey(testKey));
    }
}
