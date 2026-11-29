package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange: create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "unitTestFilter";

        // Act: add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // Use reflection to obtain the internal map that stores permanent method filters
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) field.get(null);

        try {
            // Assert: the map contains the newly added filter under the correct name
            assertNotNull("Permanent method filter map should not be null", permanentFilters);
            assertTrue("Permanent method filter map should contain the added filter name",
                    permanentFilters.containsKey(filterName));
            assertSame("The stored filter should be the same instance that was added",
                    mockFilter, permanentFilters.get(filterName));
        } finally {
            // Clean‑up: remove the test entry so it does not affect other tests
            permanentFilters.remove(filterName);
        }
    }
}
