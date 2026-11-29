package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the private static map that holds permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state before the test
        permanentFilters.clear();

        // Create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Add the permanent filter using the method under test
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", mockFilter);

        // Verify that the filter was registered correctly
        assertEquals("Exactly one permanent filter should be registered", 1, permanentFilters.size());
        assertTrue("The map should contain the key 'myTestFilter'", permanentFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, permanentFilters.get("myTestFilter"));

        // Clean up to avoid side‑effects for other tests
        permanentFilters.clear();
    }
}
