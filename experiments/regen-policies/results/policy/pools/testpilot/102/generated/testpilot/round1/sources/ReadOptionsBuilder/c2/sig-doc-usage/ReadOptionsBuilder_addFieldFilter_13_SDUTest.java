package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the method should return the same builder (for chaining)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the filters
        Field filtersField = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(builder);

        // Verify that the internal list now contains exactly the mock filter
        assertNotNull("Internal filter list should not be null", filters);
        assertEquals("There should be exactly one filter after addition", 1, filters.size());
        assertSame("The stored filter should be the one that was added", mockFilter, filters.get(0));
    }
}
