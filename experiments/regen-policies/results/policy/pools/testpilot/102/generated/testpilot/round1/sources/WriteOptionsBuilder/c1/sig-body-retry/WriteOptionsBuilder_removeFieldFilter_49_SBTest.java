package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    /**
     * Helper that returns the private {@code Map<String, FieldFilter>} field used by {@link WriteOptionsBuilder}
     * to store field filters.  The exact field name has changed across versions of json‑io, so this method
     * tries a few known names and finally falls back to the first {@code Map} field it can find.
     *
     * @return the {@link Field} representing the internal filter map
     * @throws NoSuchFieldException if no suitable field can be located
     */
    private static Field locateFieldFiltersMap() throws NoSuchFieldException {
        // Known names from older versions of json‑io
        String[] possibleNames = {"fieldFilters", "fieldFiltersMap", "fieldFilterMap", "filters"};
        for (String name : possibleNames) {
            try {
                Field f = WriteOptionsBuilder.class.getDeclaredField(name);
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }

        // Fallback: pick the first Map field we encounter
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }

        throw new NoSuchFieldException("Unable to locate the internal Map<String, FieldFilter> in WriteOptionsBuilder");
    }

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and inject a named field filter via reflection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Locate the internal map that holds the field filters
        Field fieldFiltersField = locateFieldFiltersMap();

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(builder);

        // Ensure the map is initially empty (defensive check)
        assertTrue("Internal filter map should start empty", fieldFilters.isEmpty());

        // Put a mock filter into the map with a known name
        String filterName = "myTestFilter";
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        fieldFilters.put(filterName, mockFilter);

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", fieldFilters.containsKey(filterName));

        // Act: invoke the method under test
        builder.removeFieldFilter(filterName);

        // Assert: the filter should have been removed from the internal map
        assertFalse("Filter should be removed after calling removeFieldFilter", fieldFilters.containsKey(filterName));
    }
}
