package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_STest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Create a named method filter that will be added permanently.
        final String filterName = "myTestFilter";
        MethodFilter filter = new NamedMethodFilter(filterName, "getSecret");

        // Use reflection to obtain the internal map that holds permanent filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for this test (remove the filter if it already exists).
        permanentFilters.remove(filterName);

        // Verify the filter is not present before adding.
        assertFalse("Filter should not be present before adding", permanentFilters.containsKey(filterName));

        // Add the filter permanently.
        WriteOptionsBuilder.addPermanentMethodFilter(filter);

        // Verify the filter was added.
        assertTrue("Filter should be present after adding", permanentFilters.containsKey(filterName));
        assertSame("Stored filter should be the same instance", filter, permanentFilters.get(filterName));

        // --- Act -------------------------------------------------------------
        // Remove the filter using the static method under test.
        WriteOptionsBuilder.removePermanentMethodFilter(filterName);

        // --- Assert -----------------------------------------------------------
        // The filter should no longer be present in the internal map.
        assertFalse("Filter should be removed after calling removePermanentMethodFilter",
                permanentFilters.containsKey(filterName));

        // Removing a non‑existent filter should not throw an exception.
        // (Calling again should be a no‑op.)
        WriteOptionsBuilder.removePermanentMethodFilter("nonExistentFilter");
        // No exception means the test passes for this part.
    }
}
