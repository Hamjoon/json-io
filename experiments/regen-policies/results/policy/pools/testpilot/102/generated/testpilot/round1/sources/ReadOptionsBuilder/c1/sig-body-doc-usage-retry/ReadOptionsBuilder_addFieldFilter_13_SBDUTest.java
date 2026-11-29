package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 */
public class ReadOptionsBuilder_addFieldFilter_13_SBDUTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock field filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the options
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the options contain exactly the filter we added
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("Field filter list should be initialized", options.getFieldFilters());
        assertEquals("There should be exactly one filter in the list", 1, options.getFieldFilters().size());
        assertSame("The filter in the list should be the one we added",
                mockFilter, options.getFieldFilters().get(0));
    }
}
