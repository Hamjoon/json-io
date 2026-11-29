package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a named method filter
        MethodFilter filter = new NamedMethodFilter("removeMe");
        builder.addMethodFilter(filter);

        // Use reflection to obtain the internal filter list
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filtersField.get(builder);

        // Verify the filter was added
        assertEquals("Expected one filter after addition", 1, filters.size());
        assertTrue("Filter list should contain the added filter",
                filters.stream().anyMatch(f -> f instanceof NamedMethodFilter &&
                        ((NamedMethodFilter) f).getName().equals("removeMe")));

        // Remove the filter by name
        builder.removeMethodFilter("removeMe");

        // Verify the filter was removed
        assertEquals("Expected no filters after removal", 0, filters.size());

        // Removing a non‑existent filter should leave the list unchanged (still empty)
        builder.removeMethodFilter("doesNotExist");
        assertEquals("Removing a non‑existent filter should not add anything", 0, filters.size());
    }
}
