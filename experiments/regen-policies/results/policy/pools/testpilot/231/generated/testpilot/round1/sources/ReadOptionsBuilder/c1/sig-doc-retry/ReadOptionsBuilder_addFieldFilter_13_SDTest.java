package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a concrete FieldFilter implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();

        // Act: add the filter and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returnedBuilder = builder.addFieldFilter(filter);

        // Assert: the builder returned is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        assertNotNull("ReadOptions should not be null after build()", options);

        // Use reflection to obtain the internal list of field filters (the public API does not expose it)
        Field field = options.getClass().getDeclaredField("fieldFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) field.get(options);

        assertNotNull("Internal field filter list should not be null", filters);
        assertThat("Field filter list should contain the added filter", filters, hasItem(filter));
    }
}
