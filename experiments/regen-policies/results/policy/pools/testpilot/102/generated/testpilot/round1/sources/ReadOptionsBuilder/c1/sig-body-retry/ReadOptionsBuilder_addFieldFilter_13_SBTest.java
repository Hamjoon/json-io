package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the ReadOptions instance
        builder.addFieldFilter(mockFilter);
        Object readOptions = builder.build(); // build() returns the concrete ReadOptions object

        // Assert: the internal fieldFilters list of the built ReadOptions contains the mock filter
        // Use reflection because ReadOptions does not expose the list via a public accessor.
        Field fieldFiltersField = readOptions.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(readOptions);

        assertNotNull("fieldFilters list should not be null", fieldFilters);
        // The builder may add default filters; we only need to ensure our mock is present.
        assertTrue("The filter stored should be the one that was added", fieldFilters.contains(mockFilter));
    }
}
