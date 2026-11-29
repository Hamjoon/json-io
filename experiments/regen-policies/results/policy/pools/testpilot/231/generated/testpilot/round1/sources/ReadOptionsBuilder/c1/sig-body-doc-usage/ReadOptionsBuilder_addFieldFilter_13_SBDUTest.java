package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Act: add the filter to the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the internal fieldFilters list contains exactly the filter we added
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);

        assertNotNull("fieldFilters list should not be null", fieldFilters);
        assertEquals("fieldFilters list should contain exactly one element", 1, fieldFilters.size());
        assertSame("The stored filter should be the same instance that was added", mockFilter, fieldFilters.get(0));
    }
}
