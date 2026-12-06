package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertNotNull;

public class ReadOptionsBuilder_addFieldFilter_12_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Build the ReadOptions instance that the builder creates
        ReadOptions options = builder.build();

        // Verify that the options object is not null
        assertNotNull("ReadOptions should be built", options);

        // Use reflection to obtain the internal list of field filters
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);

        // Assert – the list contains the filter we added
        assertThat("Field filter list should contain the added filter", fieldFilters, hasItem(mockFilter));
    }
}
