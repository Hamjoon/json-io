package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // The WriteOptionsBuilder stores permanent field filters in a private static map.
        // In the current implementation the field is named PERMANENT_FIELD_FILTERS.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test
        permanentMap.clear();

        // Create a simple FieldFilter that always returns false (i.e., filters out every field)
        FieldFilter alwaysFalseFilter = accessor -> false;

        // Add the filter using the method under test
        WriteOptionsBuilder.addPermanentFieldFilter("alwaysFalse", alwaysFalseFilter);

        // Verify that the filter was stored under the correct name
        assertTrue("Permanent map should contain the added filter", permanentMap.containsKey("alwaysFalse"));
        assertSame("Stored filter should be the same instance that was added",
                alwaysFalseFilter, permanentMap.get("alwaysFalse"));

        // Add a second filter with a different name and verify both are present
        FieldFilter alwaysTrueFilter = accessor -> true;
        WriteOptionsBuilder.addPermanentFieldFilter("alwaysTrue", alwaysTrueFilter);

        assertEquals("There should be exactly two permanent filters", 2, permanentMap.size());
        assertTrue(permanentMap.containsKey("alwaysTrue"));
        assertSame(alwaysTrueFilter, permanentMap.get("alwaysTrue"));

        // Clean up to avoid side‑effects for other tests
        permanentMap.clear();
    }
}
