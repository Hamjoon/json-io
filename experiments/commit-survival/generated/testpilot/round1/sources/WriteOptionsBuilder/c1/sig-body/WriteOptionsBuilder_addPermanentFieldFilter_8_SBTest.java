package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_8_SBTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the private static map that stores permanent field filters
        Map<String, FieldFilter> baseFieldFilters = getBaseFieldFilters();

        // Ensure the test key is not present before we start
        String testKey = "myTestKey";
        baseFieldFilters.remove(testKey);
        assertFalse("Map should not contain the test key before adding", baseFieldFilters.containsKey(testKey));

        // Create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Call the method under test
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, mockFilter);

        // Verify that the map now contains the key and the exact filter instance we added
        assertTrue("Map should contain the test key after adding", baseFieldFilters.containsKey(testKey));
        assertSame("The stored filter should be the same instance that was added", mockFilter, baseFieldFilters.get(testKey));

        // Clean up to avoid side‑effects for other tests
        baseFieldFilters.remove(testKey);
    }

    @SuppressWarnings("unchecked")
    private Map<String, FieldFilter> getBaseFieldFilters() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        field.setAccessible(true);
        return (Map<String, FieldFilter>) field.get(null);
    }
}
