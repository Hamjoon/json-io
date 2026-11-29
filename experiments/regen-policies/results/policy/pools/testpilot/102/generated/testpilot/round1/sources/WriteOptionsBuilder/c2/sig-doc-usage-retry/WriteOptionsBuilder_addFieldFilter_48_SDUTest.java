package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter with a name
        builder.addFieldFilter("myFilter", mockFilter);

        // The WriteOptionsBuilder does not keep the filters directly; they are transferred
        // to the WriteOptions instance when build() is called.
        WriteOptions options = builder.build();

        // Use reflection to locate the internal map that stores field filters inside WriteOptions.
        // The exact field name is not part of the public API, so we search for a Map<String, FieldFilter>.
        Field mapField = null;
        for (Field f : WriteOptions.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object candidate = f.get(options);
                if (candidate instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> testMap = (Map<String, Object>) candidate;
                    // If the map is empty we cannot be sure, but we will accept it as the candidate.
                    // Otherwise, verify that values are FieldFilter instances.
                    if (testMap.isEmpty() || testMap.values().iterator().next() instanceof FieldFilter) {
                        mapField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal field filter map via reflection", mapField);

        // Retrieve the map and verify that our filter was stored correctly.
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(options);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myFilter"));
        assertSame("Filter map should contain the exact filter instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }
}
