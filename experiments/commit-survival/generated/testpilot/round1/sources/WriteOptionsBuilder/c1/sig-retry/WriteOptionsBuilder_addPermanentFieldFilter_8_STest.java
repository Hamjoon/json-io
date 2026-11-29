package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the permanent field filter
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", mockFilter);

        // Use reflection to obtain the private static map that stores permanent filters.
        // In the current version of WriteOptionsBuilder the field is named
        // "PERMANENT_FIELD_FILTERS" (uppercase, as it is a static final constant).
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // Assert: the map contains the newly added filter under the correct key
        assertNotNull("The permanent field filter map should not be null", permanentMap);
        assertTrue("The map should contain the key 'myTestFilter'", permanentMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, permanentMap.get("myTestFilter"));

        // Cleanup: remove the test entry to avoid side‑effects for other tests
        permanentMap.remove("myTestFilter");
    }
}
