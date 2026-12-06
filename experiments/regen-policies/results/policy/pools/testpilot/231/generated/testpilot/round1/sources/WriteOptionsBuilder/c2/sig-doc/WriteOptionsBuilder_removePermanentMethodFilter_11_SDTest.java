package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SDTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Name of the filter we will register and then remove
        final String filterName = "unitTestFilter";

        // Ensure a clean state: remove the filter if it already exists
        WriteOptionsBuilder.removePermanentMethodFilter(filterName);

        // Access the internal map that holds permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Verify the map does not contain our test filter before we add it
        assertFalse("Filter should not be present before adding", permanentFilters.containsKey(filterName));

        // Add a permanent method filter
        MethodFilter testFilter = new DefaultMethodFilter(); // any concrete MethodFilter implementation
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, testFilter);

        // Verify the filter was added
        assertTrue("Filter should be present after adding", permanentFilters.containsKey(filterName));
        assertSame("Stored filter should be the same instance that was added", testFilter, permanentFilters.get(filterName));

        // Now remove the filter using the method under test
        WriteOptionsBuilder.removePermanentMethodFilter(filterName);

        // Verify the filter was removed
        assertFalse("Filter should be removed after calling removePermanentMethodFilter", permanentFilters.containsKey(filterName));

        // Removing a non‑existent filter should be a no‑op and not throw an exception
        WriteOptionsBuilder.removePermanentMethodFilter("nonExistentFilter");
        // No assertion needed – the test will fail if an exception is thrown
    }
}
