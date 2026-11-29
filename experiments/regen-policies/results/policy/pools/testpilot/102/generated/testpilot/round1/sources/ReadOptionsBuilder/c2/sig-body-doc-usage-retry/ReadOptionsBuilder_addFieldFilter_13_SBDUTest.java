package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the builder returns itself for chaining
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a List<FieldFilter> called 'fieldFilters'
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Verify that the filter was added
        assertNotNull("fieldFilters list should not be null", filters);
        // The builder may contain default filters; we only need to ensure our mock is present.
        assertTrue("The filter stored should be the same instance that was added", filters.contains(mockFilter));
        // Optionally, ensure at least one filter is present (our mock plus any defaults)
        assertTrue("fieldFilters list should contain at least one filter", filters.size() >= 1);
    }
}
