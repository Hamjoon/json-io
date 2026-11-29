package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter.
        // The current API for NamedMethodFilter expects a Class<?> argument rather than a String name.
        // We use Object.class; the filter will be identified by the simple name of this class ("Object").
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        NamedMethodFilter namedFilter = new NamedMethodFilter(Object.class, new DefaultMethodFilter());

        // The public API for adding a filter is `methodFilter`. It returns the builder for chaining.
        builder.methodFilter(namedFilter);

        // Use reflection to obtain the internal filter list so we can verify the state before removal.
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> filtersBefore = (List<Object>) filtersField.get(builder);

        // Verify that the filter we added is present.
        assertTrue("Filter list should contain the added NamedMethodFilter",
                filtersBefore.stream().anyMatch(f -> f == namedFilter));

        // Act – remove the filter by its class‑simple‑name ("Object").
        builder.removeMethodFilter("Object");

        // Retrieve the filter list again after removal.
        @SuppressWarnings("unchecked")
        List<Object> filtersAfter = (List<Object>) filtersField.get(builder);

        // Assert – the filter should no longer be present.
        assertFalse("Filter list should no longer contain the removed NamedMethodFilter",
                filtersAfter.stream().anyMatch(f -> f == namedFilter));
    }
}
