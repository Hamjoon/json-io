package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_SBDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the internal map that stores permanent field filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test key.
        baseFieldFilters.remove("testFilter");

        // Create a simple FieldFilter implementation.
        FieldFilter testFilter = new FieldFilter() {
            @Override
            public boolean include(Accessor accessor) {
                // For testing purposes, simply exclude everything.
                return false;
            }
        };

        // Invoke the method under test.
        WriteOptionsBuilder.addPermanentFieldFilter("testFilter", testFilter);

        // Verify that the filter was added to the internal map.
        assertTrue("BASE_FIELD_FILTERS should contain the key 'testFilter'", baseFieldFilters.containsKey("testFilter"));
        assertSame("The stored filter should be the same instance that was added", testFilter, baseFieldFilters.get("testFilter"));

        // Clean up after ourselves so other tests are not affected.
        baseFieldFilters.remove("testFilter");
    }
}
