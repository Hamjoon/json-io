package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // -----------------------------------------------------------------
        // Locate the private static map that holds the permanent field filters.
        // The field name has changed in recent versions of json‑io, so we try
        // both the old name (used by the original test) and the new constant‑style
        // name. If neither exists the test will fail with a clear message.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        } catch (NoSuchFieldException e) {
            // Newer versions use an all‑caps constant name.
            try {
                mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
            } catch (NoSuchFieldException ex) {
                throw new AssertionError("Unable to locate the permanent field‑filter map in WriteOptionsBuilder", ex);
            }
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // -----------------------------------------------------------------
        // Ensure a clean state for the test.
        // -----------------------------------------------------------------
        permanentMap.clear();

        // -----------------------------------------------------------------
        // Add a mock filter and verify it is stored.
        // -----------------------------------------------------------------
        FieldFilter firstMock = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", firstMock);

        assertTrue("Permanent map should contain the added filter name", permanentMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                firstMock, permanentMap.get("myTestFilter"));

        // -----------------------------------------------------------------
        // Add a second filter with the same name – the new filter should replace the old one.
        // -----------------------------------------------------------------
        FieldFilter secondMock = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", secondMock);

        assertEquals("Map should still contain exactly one entry", 1, permanentMap.size());
        assertSame("The filter should have been replaced with the new instance",
                secondMock, permanentMap.get("myTestFilter"));
    }
}
