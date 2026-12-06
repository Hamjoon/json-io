package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – locate the private static map that holds permanent filters
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (java.util.Map.class.isAssignableFrom(f.getType())) {
                // we expect a map with generic type <String, FieldFilter>
                // there is only one such static field in the class
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    mapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent field‑filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);
        assertNotNull(permanentMap);

        // Preserve original state so we can restore it after the test
        int originalSize = permanentMap.size();
        String testName = "unitTestPermanentFilter";

        // Ensure the test name is not already present (clean state)
        if (permanentMap.containsKey(testName)) {
            permanentMap.remove(testName);
            originalSize--;
        }

        // -----------------------------------------------------------------
        // Act – add a permanent field filter
        // -----------------------------------------------------------------
        FieldFilter filter = (field, obj) -> false; // filter out every field
        WriteOptionsBuilder.addPermanentFieldFilter(testName, filter);

        // -----------------------------------------------------------------
        // Assert – the map now contains the new filter under the given name
        // -----------------------------------------------------------------
        assertEquals("Permanent filter map size should have increased by one",
                originalSize + 1, permanentMap.size());
        assertTrue("Permanent filter map should contain the test name",
                permanentMap.containsKey(testName));
        assertSame("Stored filter should be the same instance that was added",
                filter, permanentMap.get(testName));

        // -----------------------------------------------------------------
        // Clean‑up – remove the test entry to avoid side‑effects for other tests
        // -----------------------------------------------------------------
        permanentMap.remove(testName);
        assertEquals("Permanent filter map should be restored to original size",
                originalSize, permanentMap.size());
    }
}
