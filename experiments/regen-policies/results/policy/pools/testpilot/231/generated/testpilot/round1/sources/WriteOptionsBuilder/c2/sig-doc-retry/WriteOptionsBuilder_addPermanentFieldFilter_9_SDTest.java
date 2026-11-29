package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    /**
     * Helper that discovers the private static {@code Map<String, FieldFilter>} used by
     * {@link WriteOptionsBuilder} to store permanent field filters.  The exact field name
     * may differ between library versions, so we locate it by type and modifiers rather
     * than by a hard‑coded name.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> getPermanentFiltersMap() throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // Must be static and a Map (raw type check is sufficient at runtime)
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null);
                if (value instanceof Map) {
                    return (Map<String, FieldFilter>) value;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent field‑filter map in WriteOptionsBuilder");
    }

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the private static map that holds permanent field filters (dynamic discovery)
        Map<String, FieldFilter> permanentFilters = getPermanentFiltersMap();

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
