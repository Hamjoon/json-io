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
        // Obtain the private static map that holds permanent field filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test.
        permanentMap.clear();

        // Create a mock FieldFilter.
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Add the filter under a name.
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", mockFilter);

        // Verify that the map now contains the entry.
        assertTrue("Permanent map should contain the added filter name", permanentMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added", mockFilter, permanentMap.get("myTestFilter"));

        // Add a second filter with the same name to ensure replacement works.
        FieldFilter secondMock = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", secondMock);

        // The map should still have only one entry for the name, but the value should be the new filter.
        assertEquals("Map should still contain exactly one entry", 1, permanentMap.size());
        assertSame("The filter should have been replaced with the new instance", secondMock, permanentMap.get("myTestFilter"));
    }
}
