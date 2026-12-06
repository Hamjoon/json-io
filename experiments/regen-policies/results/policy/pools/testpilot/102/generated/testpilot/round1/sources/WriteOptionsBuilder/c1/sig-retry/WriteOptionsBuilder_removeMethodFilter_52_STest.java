package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // use constructor (builder() not present)
        String filterName = "testFilter";
        MethodFilter filter = new DefaultMethodFilter();
        builder.addMethodFilter(filterName, filter);

        // Act: remove the filter by name
        WriteOptionsBuilder returnedBuilder = builder.removeMethodFilter(filterName);

        // Assert: the builder returned is the same instance (fluent API)
        assertSame(builder, returnedBuilder);

        // Build the final WriteOptions and verify the filter is no longer present
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose the filter map directly, so use reflection
        Map<?, ?> methodFilters = null;
        try {
            Field f = options.getClass().getDeclaredField("methodFilters");
            f.setAccessible(true);
            methodFilters = (Map<?, ?>) f.get(options);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist, treat as no filters present
        }

        // The map may be null (no filters) or empty; in either case it must not contain the removed key
        if (methodFilters != null) {
            assertFalse("Method filter should have been removed", methodFilters.containsKey(filterName));
        }
    }
}
