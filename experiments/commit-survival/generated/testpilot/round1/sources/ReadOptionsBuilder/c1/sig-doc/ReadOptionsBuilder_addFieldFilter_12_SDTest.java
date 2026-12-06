package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 */
public class ReadOptionsBuilder_addFieldFilter_12_SDTest {

    @Test
    public void testAddFieldFilter() {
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

        // Verify that the options contain the filter we added
        assertNotNull("ReadOptions should not be null after build()", options);
        assertThat("Field filter list should contain the added filter",
                options.getFieldFilters(), Matchers.hasItem(mockFilter));
    }
}
