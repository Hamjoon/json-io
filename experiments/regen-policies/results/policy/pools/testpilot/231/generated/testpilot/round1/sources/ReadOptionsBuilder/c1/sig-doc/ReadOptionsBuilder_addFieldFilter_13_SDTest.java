package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a concrete FieldFilter implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();

        // Act: add the filter and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returnedBuilder = builder.addFieldFilter(filter);

        // Assert: the builder returned is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify the filter was stored
        ReadOptions options = builder.build();

        assertNotNull("ReadOptions should not be null after build()", options);
        assertThat("Field filter list should contain the added filter",
                options.getFieldFilters(), hasItem(filter));
    }
}
