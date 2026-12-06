package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 */
public class ReadOptionsBuilder_addFieldFilter_12_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.addFieldFilter(mockFilter);

        // Assert – the builder should be returned for chaining
        assertSame("addFieldFilter should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify that the options object is not null
        assertNotNull("ReadOptions should not be null after build()", options);

        // Use reflection to obtain the (possibly non‑public) fieldFilters list from ReadOptions
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);

        // Verify that the list contains the filter we added
        assertNotNull("Field filter list should not be null", fieldFilters);
        assertThat("Field filter list should contain the added filter",
                fieldFilters, Matchers.hasItem(mockFilter));
    }
}
