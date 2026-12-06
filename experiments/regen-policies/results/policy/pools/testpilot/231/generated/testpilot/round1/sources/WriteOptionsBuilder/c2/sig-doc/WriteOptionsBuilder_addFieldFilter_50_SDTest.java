package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter under a known name
        builder.addFieldFilter("myTestFilter", mockFilter);

        // Assert: locate the internal map that stores field filters via reflection
        Field[] declaredFields = WriteOptionsBuilder.class.getDeclaredFields();
        Map<?,?> filterMap = null;
        for (Field f : declaredFields) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                // The map should be a Map<String, FieldFilter>
                if (value != null && value instanceof Map) {
                    // crude type check – we only need the map that contains our entry
                    @SuppressWarnings("unchecked")
                    Map<String, FieldFilter> candidate = (Map<String, FieldFilter>) value;
                    if (candidate.containsKey("myTestFilter")) {
                        filterMap = candidate;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal field‑filter map in WriteOptionsBuilder", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myTestFilter"));
    }
}
