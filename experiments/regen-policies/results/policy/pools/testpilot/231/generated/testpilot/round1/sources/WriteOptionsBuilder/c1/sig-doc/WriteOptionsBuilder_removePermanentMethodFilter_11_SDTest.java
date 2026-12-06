package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_SDTest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Ensure a clean start – remove any leftover filter with the same name
        WriteOptionsBuilder.removePermanentMethodFilter("testFilter");

        // Create a mock MethodFilter and register it permanently
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("testFilter", mockFilter);

        // Access the private static map that holds the permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Verify that the filter was successfully added
        assertTrue("The filter should be present after registration", permanentFilters.containsKey("testFilter"));

        // Now remove the filter using the method under test
        WriteOptionsBuilder.removePermanentMethodFilter("testFilter");

        // Verify that the filter has been removed
        assertFalse("The filter should no longer be present after removal", permanentFilters.containsKey("testFilter"));

        // Removing a non‑existent filter name should be a no‑op and must not throw an exception
        WriteOptionsBuilder.removePermanentMethodFilter("nonExistentFilter");
    }
}
