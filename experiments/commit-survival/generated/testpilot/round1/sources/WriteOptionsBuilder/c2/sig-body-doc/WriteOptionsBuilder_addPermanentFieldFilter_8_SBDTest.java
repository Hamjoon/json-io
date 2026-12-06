package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_SBDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Access the private static BASE_FIELD_FILTERS map via reflection
        Class<?> builderClass = WriteOptionsBuilder.class;
        java.lang.reflect.Field mapField = builderClass.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Record the original state so we can restore it after the test
        int originalSize = baseFieldFilters.size();
        boolean hadKey = baseFieldFilters.containsKey("testPermanentFilter");
        FieldFilter originalFilter = baseFieldFilters.get("testPermanentFilter");

        try {
            // Create a simple FieldFilter implementation
            FieldFilter testFilter = new FieldFilter() {
                @Override
                public boolean include(Field field, Object object) {
                    // Exclude everything – the logic itself is not important for this test
                    return false;
                }
            };

            // Invoke the method under test
            WriteOptionsBuilder.addPermanentFieldFilter("testPermanentFilter", testFilter);

            // Verify that the map now contains the new entry
            assertEquals("BASE_FIELD_FILTERS size should have increased by 1",
                    originalSize + (hadKey ? 0 : 1), baseFieldFilters.size());
            assertTrue("BASE_FIELD_FILTERS should contain the new key",
                    baseFieldFilters.containsKey("testPermanentFilter"));
            assertSame("The stored filter should be the same instance that was added",
                    testFilter, baseFieldFilters.get("testPermanentFilter"));
        } finally {
            // Clean up: restore the original map state to avoid side‑effects for other tests
            if (hadKey) {
                baseFieldFilters.put("testPermanentFilter", originalFilter);
            } else {
                baseFieldFilters.remove("testPermanentFilter");
            }
        }
    }
}
