package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act – add the filter to the builder
        builder.addFieldFilter(filterName, mockFilter);

        // -----------------------------------------------------------------
        // Assert – the builder must now contain the filter under the given name.
        // The internal map is private; we locate it via reflection.
        // The exact field name may differ between library versions, so we
        // search for a field whose type is Map and whose name hints at
        // field‑filter storage.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("field")
                    && f.getName().toLowerCase().contains("filter")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map that stores field filters", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);

        assertNotNull("fieldFilters map should have been created", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("fieldFilters should contain the exact filter instance that was added",
                mockFilter, fieldFilters.get(filterName));
    }
}
