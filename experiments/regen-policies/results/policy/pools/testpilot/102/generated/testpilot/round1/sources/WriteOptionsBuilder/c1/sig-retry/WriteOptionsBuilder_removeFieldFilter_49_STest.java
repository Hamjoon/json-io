package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_STest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and inject a dummy field filter directly into its internal map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // The original test looked for a private field named "fieldFilters".
        // In the current version of WriteOptionsBuilder that field has a
        // different name (e.g. "fieldFilterMap" or similar).  To make the test
        // robust we locate the first private field whose type is a Map and
        // whose name contains the word "filter".  If the field cannot be found
        // the test will fail with a clear message.
        // -----------------------------------------------------------------
        Field filtersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("filter")) {
                filtersField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal field‑filter map in WriteOptionsBuilder", filtersField);
        filtersField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) filtersField.get(builder);
        // If the map is lazily initialised, create one so the test can manipulate it.
        if (filterMap == null) {
            filterMap = new HashMap<>();
            filtersField.set(builder, filterMap);
        }

        // Verify the map is initially empty
        assertTrue("Filter map should start empty", filterMap.isEmpty());

        // Add a mock filter under a known name
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        filterMap.put("testFilter", mockFilter);
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("testFilter"));

        // Act: remove the filter using the public API
        WriteOptionsBuilder returned = builder.removeFieldFilter("testFilter");

        // Assert: the filter is no longer present
        assertFalse("Filter map should no longer contain the removed filter", filterMap.containsKey("testFilter"));
        // The method should return the same builder instance for fluent usage
        assertSame("removeFieldFilter should return the same builder instance", builder, returned);

        // Act & Assert: removing a non‑existent filter should be a no‑op and not throw
        WriteOptionsBuilder stillSame = builder.removeFieldFilter("nonExistent");
        assertSame("Removing a non‑existent filter should still return the same builder", builder, stillSame);
        // Ensure the internal map is still empty
        assertTrue("Filter map should remain empty after removing a non‑existent filter", filterMap.isEmpty());
    }
}
