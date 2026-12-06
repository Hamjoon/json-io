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

public class ReadOptionsBuilder_addFieldFilter_12_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder and build the options object
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the internal list of field filters in the built ReadOptions contains the added filter
        Field internalListField = ReadOptions.class.getDeclaredField("fieldFilters");
        internalListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) internalListField.get(options);

        assertThat(filters, hasItem(mockFilter));
    }
}
