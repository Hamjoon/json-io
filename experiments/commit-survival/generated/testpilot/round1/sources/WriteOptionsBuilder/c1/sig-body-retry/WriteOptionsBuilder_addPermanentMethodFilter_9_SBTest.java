package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_SBTest {

    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getBaseMethodFilters() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        field.setAccessible(true);
        return (Map<String, MethodFilter>) field.get(null);
    }

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the internal map that stores permanent method filters
        Map<String, MethodFilter> baseFilters = getBaseMethodFilters();

        // Remember original state so we can restore it after the test
        int originalSize = baseFilters.size();
        boolean hadExisting = baseFilters.containsKey("myTestFilter");
        MethodFilter original = baseFilters.get("myTestFilter");

        try {
            // Create a simple MethodFilter implementation that rejects everything
            MethodFilter filterA = new MethodFilter() {
                @Override
                public boolean filter(Class<?> clazz, String methodName) {
                    // reject all methods
                    return false;
                }
            };

            // Add the filter using the static method under test
            WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filterA);

            // Verify that the map now contains the new entry
            assertTrue("BASE_METHOD_FILTERS should contain the new key", baseFilters.containsKey("myTestFilter"));
            assertSame("Stored filter should be the same instance that was added", filterA, baseFilters.get("myTestFilter"));
            assertEquals("Map size should have increased by one", originalSize + (hadExisting ? 0 : 1), baseFilters.size());

            // Add a second filter with the same name to ensure it overwrites the previous one
            MethodFilter filterB = new MethodFilter() {
                @Override
                public boolean filter(Class<?> clazz, String methodName) {
                    // accept all methods
                    return true;
                }
            };
            WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filterB);

            // Verify that the entry was replaced, not duplicated
            assertSame("Filter should be replaced with the new instance", filterB, baseFilters.get("myTestFilter"));
            assertEquals("Map size should remain unchanged after replacement", originalSize + (hadExisting ? 0 : 1), baseFilters.size());

        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (hadExisting) {
                baseFilters.put("myTestFilter", original);
            } else {
                baseFilters.remove("myTestFilter");
            }
            // Ensure the map size is back to what it was before the test
            assertEquals("BASE_METHOD_FILTERS should be restored to original size", originalSize, baseFilters.size());
        }
    }
}
