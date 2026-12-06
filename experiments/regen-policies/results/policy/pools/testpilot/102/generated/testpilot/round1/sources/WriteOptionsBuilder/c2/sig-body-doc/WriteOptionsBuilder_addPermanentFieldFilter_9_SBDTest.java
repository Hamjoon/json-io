package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the permanent field filter
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, mockFilter);

        // Use reflection to obtain the private static map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Assert: the map contains the newly added filter with the correct key and value
        assertTrue("BASE_FIELD_FILTERS should contain the added filter name", baseFieldFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added", mockFilter, baseFieldFilters.get(filterName));

        // Clean‑up: remove the test entry so it does not affect other tests
        baseFieldFilters.remove(filterName);
    }
}
