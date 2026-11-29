package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Access the private static map that holds permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure the test key is not already present (clean state)
        assertFalse("Pre‑condition failed: filter key already present", permanentFilters.containsKey("myTestFilter"));

        // Create a simple filter and add it permanently.
        // NamedMethodFilter requires the target class and the method name.
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filter);

        // Verify that the filter was stored correctly
        assertTrue("Filter key should be present after addition", permanentFilters.containsKey("myTestFilter"));
        assertSame("Stored filter instance should be the same as the one added", filter, permanentFilters.get("myTestFilter"));

        // Clean up to avoid side‑effects for other tests
        permanentFilters.remove("myTestFilter");
        assertFalse("Cleanup failed: filter key should be removed", permanentFilters.containsKey("myTestFilter"));
    }
}
