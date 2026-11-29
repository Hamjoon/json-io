package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter under a specific name
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Retrieve the internal map that stores field filters.
        // The field name may differ between library versions, so we try a
        // direct lookup first and fall back to a reflective search for any
        // Map<String, FieldFilter> field.
        // -----------------------------------------------------------------
        Map<String, FieldFilter> filterMap = null;

        // 1) Try the documented field name.
        try {
            Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, FieldFilter> map = (Map<String, FieldFilter>) mapField.get(builder);
            filterMap = map;
        } catch (NoSuchFieldException ignored) {
            // 2) If that fails, look for any Map field whose generic type matches.
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<?, ?> possibleMap = (Map<?, ?>) f.get(builder);
                    // Heuristic: check that the map contains our key after insertion.
                    if (possibleMap != null && possibleMap.containsKey("myFilter")) {
                        @SuppressWarnings("unchecked")
                        Map<String, FieldFilter> casted = (Map<String, FieldFilter>) possibleMap;
                        filterMap = casted;
                        break;
                    }
                }
            }
        }

        // 3) As a last resort, use a public accessor if it exists.
        if (filterMap == null) {
            try {
                // Look for a method named getFieldFilters (no args)
                java.lang.reflect.Method getter = WriteOptionsBuilder.class.getMethod("getFieldFilters");
                @SuppressWarnings("unchecked")
                Map<String, FieldFilter> map = (Map<String, FieldFilter>) getter.invoke(builder);
                filterMap = map;
            } catch (NoSuchMethodException ignored) {
                // nothing to do – will fail the assertions below.
            }
        }

        // Verify we actually obtained the map.
        assertNotNull("Unable to locate the internal fieldFilters map via reflection or accessor", filterMap);

        // Verify the map now contains exactly one entry with the correct key and value
        assertEquals("There should be exactly one field filter registered", 1, filterMap.size());
        assertTrue("The map should contain the key 'myFilter'", filterMap.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }
}
