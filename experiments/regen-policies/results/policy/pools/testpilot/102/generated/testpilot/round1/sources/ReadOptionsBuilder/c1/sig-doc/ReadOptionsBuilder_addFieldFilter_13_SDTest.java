package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the mock filter to the builder
        builder.addFieldFilter(mockFilter);

        // Assert: the internal list of field filters now contains the mock filter
        // The field name used by ReadOptionsBuilder is "fieldFilters" (as per library source).
        Field field = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) field.get(builder);

        assertNotNull("Field filter list should not be null after adding a filter", filters);
        assertTrue("Field filter list should contain the added filter", filters.contains(mockFilter));
    }
}
