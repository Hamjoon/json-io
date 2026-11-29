package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)} correctly registers the supplied
 * {@link FieldFilter} so that it is present in the resulting {@link ReadOptions}.
 */
public class ReadOptionsBuilder_addFieldFilter_13_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the options
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the internal list of field filters contains the mock filter.
        // The ReadOptions class does not expose the list publicly, so we use reflection.
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);

        assertNotNull("Field filters list should not be null", fieldFilters);
        assertThat("Field filters list should contain the added filter", fieldFilters, hasItem(mockFilter));
    }
}
