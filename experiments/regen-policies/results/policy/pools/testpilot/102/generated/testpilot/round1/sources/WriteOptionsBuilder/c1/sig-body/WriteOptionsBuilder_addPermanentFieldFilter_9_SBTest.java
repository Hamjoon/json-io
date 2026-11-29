package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // The name we will use for the test entry
        final String testKey = "testPermanentFieldFilter";

        // Access the private static map that stores the permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state before the test runs
        baseFieldFilters.remove(testKey);
        assertFalse("Map should not contain the test key before adding", baseFieldFilters.containsKey(testKey));

        // Create a mock FieldFilter (the actual behavior is irrelevant for this test)
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Invoke the method under test
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, mockFilter);

        // Verify that the map now contains the entry and that the stored filter is the same instance we passed
        assertTrue("Map should contain the test key after adding", baseFieldFilters.containsKey(testKey));
        assertSame("Stored filter should be the same instance that was added", mockFilter, baseFieldFilters.get(testKey));

        // Clean up to avoid side‑effects for other tests
        baseFieldFilters.remove(testKey);
    }
}
