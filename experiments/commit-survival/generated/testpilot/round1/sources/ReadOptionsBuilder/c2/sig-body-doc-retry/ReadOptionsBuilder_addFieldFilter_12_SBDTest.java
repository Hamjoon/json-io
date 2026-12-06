package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Use reflection to obtain the internal options object and its fieldFilters list
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Record the initial number of filters (the builder may contain defaults)
        int initialSize = filters.size();

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the method returns the same builder (for chaining)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Verify that the filter list size increased by exactly one
        int newSize = filters.size();
        assertEquals("Filter list size should increase by one after adding a filter",
                initialSize + 1, newSize);

        // Verify that the added filter is present and is the same instance supplied
        assertTrue("The added filter should be present in the list",
                filters.contains(mockFilter));
        // Optionally, verify that the last element is the mock (if order matters)
        assertSame("The last filter should be the mock filter added",
                mockFilter, filters.get(filters.size() - 1));
    }
}
