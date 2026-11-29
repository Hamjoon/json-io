package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a fresh builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);
        // Build the ReadOptions instance that actually holds the filters
        ReadOptions options = builder.build();

        // Assert – the method should return the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal list that stores the filters in ReadOptions
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Verify that the list now contains exactly the mock filter we added
        assertNotNull("Internal fieldFilters list should not be null", filters);
        assertEquals("There should be exactly one filter in the list", 1, filters.size());
        assertSame("The stored filter should be the same instance that was added", mockFilter, filters.get(0));
    }
}
