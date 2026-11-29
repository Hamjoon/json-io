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
        // Access the private static BASE_FIELD_FILTERS map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test key
        final String testKey = "testFilter";
        FieldFilter previous = baseFieldFilters.remove(testKey);
        try {
            // Verify the key is not present before the call
            assertFalse("Map should not contain the test key before adding", baseFieldFilters.containsKey(testKey));

            // Create a mock FieldFilter
            FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
            // Add the filter using the static method under test
            WriteOptionsBuilder.addPermanentFieldFilter(testKey, mockFilter);

            // Verify that the map now contains the key and the exact filter instance
            assertTrue("Map should contain the test key after adding", baseFieldFilters.containsKey(testKey));
            assertSame("Stored filter should be the same instance that was added", mockFilter, baseFieldFilters.get(testKey));

            // Add a second filter with the same key to ensure replacement works
            FieldFilter secondMock = Mockito.mock(FieldFilter.class);
            WriteOptionsBuilder.addPermanentFieldFilter(testKey, secondMock);
            assertSame("Stored filter should be replaced with the new instance", secondMock, baseFieldFilters.get(testKey));
        } finally {
            // Restore original state to avoid side‑effects on other tests
            if (previous != null) {
                baseFieldFilters.put(testKey, previous);
            } else {
                baseFieldFilters.remove(testKey);
            }
        }
    }
}
