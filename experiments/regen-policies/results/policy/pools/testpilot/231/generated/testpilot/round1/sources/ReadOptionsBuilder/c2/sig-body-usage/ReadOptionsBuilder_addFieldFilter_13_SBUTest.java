package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = org.mockito.Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Use reflection to obtain the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the fieldFilters list inside the options object
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Assert: the list contains the filter we added and its size is exactly 1
        assertNotNull("fieldFilters list should not be null", filters);
        assertEquals("fieldFilters list should contain exactly one filter", 1, filters.size());
        assertTrue("fieldFilters list should contain the added filter", filters.contains(mockFilter));
    }
}
