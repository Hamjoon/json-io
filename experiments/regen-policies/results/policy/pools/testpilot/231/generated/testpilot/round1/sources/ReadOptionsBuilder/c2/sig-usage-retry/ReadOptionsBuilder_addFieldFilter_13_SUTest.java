package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter to a new builder and build the options object
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal list that stores the filters.
        // The field that actually holds the filters lives in ReadOptions, not in the builder.
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Assert – the list should contain exactly the filter we added
        assertNotNull("The internal filter list should not be null", filters);
        assertEquals("There should be exactly one filter in the list", 1, filters.size());
        assertSame("The filter stored in the options should be the one we added",
                mockFilter, filters.get(0));
    }
}
