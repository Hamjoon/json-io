package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the private static map that holds permanent field filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state before the test.
        permanentFilters.clear();

        // Create a simple FieldFilter implementation.
        FieldFilter testFilter = (field, obj) -> false; // filter that always excludes the field

        // Invoke the method under test.
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", testFilter);

        // Verify that the filter was added to the permanent map.
        assertEquals("Permanent filter map should contain exactly one entry", 1, permanentFilters.size());
        assertTrue("Permanent filter map should contain the key 'myTestFilter'",
                permanentFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                testFilter, permanentFilters.get("myTestFilter"));
    }
}
