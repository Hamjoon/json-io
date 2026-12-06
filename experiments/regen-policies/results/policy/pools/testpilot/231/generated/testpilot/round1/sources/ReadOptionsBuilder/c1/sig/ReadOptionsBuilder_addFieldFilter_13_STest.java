package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_STest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder and build the ReadOptions
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the built options must contain the added filter
        // The ReadOptions class exposes the list of field filters via getFieldFilters()
        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("Field filter list should not be null", filters);
        assertEquals("Exactly one filter should have been added", 1, filters.size());
        assertSame("The filter in the list should be the same instance that was added", mockFilter, filters.get(0));
    }
}
