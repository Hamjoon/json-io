package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange – create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the permanent filter
        WriteOptionsBuilder.addPermanentFieldFilter("testFilter", mockFilter);

        // Use reflection to locate the internal static map that stores permanent filters.
        // The exact field name may vary between library versions, so we locate it
        // by type (Map) and a name hint.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                String name = f.getName().toLowerCase();
                if (name.contains("fieldfilter") && (name.contains("permanent") || name.contains("static"))) {
                    mapField = f;
                    break;
                }
            }
        }
        // Fallback – if the heuristic above fails, try the historically used names.
        if (mapField == null) {
            try {
                mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
            } catch (NoSuchFieldException ignored) {
                // ignore – will be handled below
            }
        }
        if (mapField == null) {
            try {
                mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
            } catch (NoSuchFieldException ignored) {
                // ignore – will be handled below
            }
        }

        assertNotNull("Could not locate the permanent field filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // Assert – the map contains the filter under the given name and the stored instance is the same mock
        assertNotNull("Permanent field filter map should not be null", permanentMap);
        assertTrue("Map should contain the added filter name", permanentMap.containsKey("testFilter"));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, permanentMap.get("testFilter"));

        // Clean‑up – remove the test entry so it does not affect other tests
        permanentMap.remove("testFilter");
    }
}
