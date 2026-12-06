package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the mock filter to the builder
        builder.addFieldFilter(mockFilter);

        // Assert: the internal list of field filters now contains the mock filter
        // The field name in ReadOptionsBuilder is "fieldFilters" (as used in the library source)
        Field field = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) field.get(builder);

        assertNotNull("Field filter list should not be null", filters);
        assertEquals("Exactly one filter should have been added", 1, filters.size());
        assertSame("The added filter should be the same instance as the mock", mockFilter, filters.get(0));
    }
}
