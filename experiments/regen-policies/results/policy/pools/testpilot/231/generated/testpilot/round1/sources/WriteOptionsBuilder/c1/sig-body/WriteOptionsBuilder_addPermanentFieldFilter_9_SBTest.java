package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange: obtain the private static map that holds the permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test key
        String testKey = "myTestFilter";
        baseFieldFilters.remove(testKey);

        // Verify the key is not present before the call
        assertFalse("Pre‑condition failed: map should not contain the test key", baseFieldFilters.containsKey(testKey));

        // Act: add a permanent field filter
        FieldFilter filter = new EnumFieldFilter(); // any concrete FieldFilter implementation
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, filter);

        // Assert: the map now contains the entry and the stored filter is the same instance
        assertTrue("Map should contain the newly added key", baseFieldFilters.containsKey(testKey));
        assertSame("Stored filter should be the same instance that was added", filter, baseFieldFilters.get(testKey));

        // Clean‑up: remove the test entry so other tests are not affected
        baseFieldFilters.remove(testKey);
    }
}
