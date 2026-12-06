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

        // Act: add the permanent field filter via the static method
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, mockFilter);

        // Use reflection to obtain the private static BASE_FIELD_FILTERS map
        Field baseFieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        baseFieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) baseFieldFiltersField.get(null);

        // Assert: the map contains the newly added filter with the correct name and instance
        assertNotNull("BASE_FIELD_FILTERS map should not be null", baseFieldFilters);
        assertTrue("BASE_FIELD_FILTERS should contain the added filter name",
                baseFieldFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, baseFieldFilters.get(filterName));
    }
}
