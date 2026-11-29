package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Create a simple FieldFilter that excludes a field named "skipMe"
        // Note: FieldFilter's method signature is (Object object, Field field)
        FieldFilter filter = (object, field) -> !"skipMe".equals(field.getName());

        // Ensure the static map does not already contain our test key
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);
        baseFieldFilters.remove("testFilter"); // clean any previous residue

        // --- Act -------------------------------------------------------------
        WriteOptionsBuilder.addPermanentFieldFilter("testFilter", filter);

        // --- Assert ----------------------------------------------------------
        // Verify that the filter was stored in the static map under the given name
        assertTrue("BASE_FIELD_FILTERS should contain the key 'testFilter'",
                baseFieldFilters.containsKey("testFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, baseFieldFilters.get("testFilter"));

        // Clean up to avoid side‑effects for other tests
        baseFieldFilters.remove("testFilter");
    }
}
