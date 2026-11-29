package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

/**
 * Tests for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 */
public class ReadOptionsBuilder_addFieldFilter_12_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the ReadOptions instance
        builder.addFieldFilter(mockFilter);
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Assert: the internal list of field filters contains the mock we added.
        // The list is stored in a private field named "fieldFilters" inside ReadOptions.
        Field fieldFiltersField = readOptions.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(readOptions);

        assertThat("The field filter list should contain the filter added via addFieldFilter",
                fieldFilters, hasItem(mockFilter));
    }
}
