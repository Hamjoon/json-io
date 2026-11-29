package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addFieldFilter_12_STest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = org.mockito.Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the options
        ReadOptionsBuilder returnedBuilder = builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Assert: the builder (and thus the built ReadOptions) contains the filter we added
        // ReadOptions does not expose the filter list directly, so we verify via the builder.
        List<FieldFilter> filters = builder.getFieldFilters();
        assertNotNull("Field filter list should not be null", filters);
        assertThat("Field filter list should contain the added filter", filters, hasItem(mockFilter));
        assertEquals("Exactly one filter should be present", 1, filters.size());
    }
}
