package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SBDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange: create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "unitTestFilter";

        // Act: add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // Use reflection to obtain the private static map that stores the filters
        Field baseFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) baseFiltersField.get(null);

        // Assert: the map contains the newly added filter with the correct key and value
        assertTrue("BASE_METHOD_FILTERS should contain the added filter key", baseFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added", mockFilter, baseFilters.get(filterName));

        // Clean‑up: remove the test entry so other tests are not affected
        baseFilters.remove(filterName);
    }
}
