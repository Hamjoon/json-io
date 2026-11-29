package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange – create a simple FieldFilter that rejects every field
        // The current FieldFilter interface expects three parameters: the field, the target object,
        // and the field's value. We return false for all cases to reject every field.
        FieldFilter rejectAllFilter = (field, target, value) -> false;

        // Act – add the permanent filter
        WriteOptionsBuilder.addPermanentFieldFilter("rejectAll", rejectAllFilter);

        // Use reflection to obtain the private static map that stores permanent filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Assert – the map contains the newly added filter under the correct name
        assertNotNull("Permanent filter map should not be null", permanentFilters);
        assertTrue("Permanent filter map should contain the key 'rejectAll'",
                permanentFilters.containsKey("rejectAll"));
        assertSame("The stored filter should be the same instance that was added",
                rejectAllFilter, permanentFilters.get("rejectAll"));

        // Clean‑up – remove the test entry so it does not affect other tests
        permanentFilters.remove("rejectAll");
    }
}
