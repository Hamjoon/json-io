package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a distinct MethodFilter instance
        MethodFilter testFilter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                // simple implementation – never include a method
                return false;
            }
        };

        // Act – register the filter permanently
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", testFilter);

        // Assert – locate the internal static map that holds permanent method filters
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field name should contain both “method” and “filter”
                String name = f.getName().toLowerCase();
                if (name.contains("method") && name.contains("filter")) {
                    mapField = f;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate the permanent method‑filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Verify that the filter was stored under the correct key and that the stored instance is the same
        assertTrue("Permanent filter map should contain the added key", permanentFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the exact instance that was added", testFilter,
                permanentFilters.get("myTestFilter"));

        // Clean‑up – remove the test entry so it does not affect other tests
        permanentFilters.remove("myTestFilter");
    }
}
