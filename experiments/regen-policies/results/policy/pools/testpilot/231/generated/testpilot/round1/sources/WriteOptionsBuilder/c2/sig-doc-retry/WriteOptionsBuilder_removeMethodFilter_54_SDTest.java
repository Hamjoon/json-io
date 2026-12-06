package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // a filter that would exclude any method named "toString"
        MethodFilter toStringFilter = (method, accessor) -> method.getName().equals("toString");

        // add the filter with a name so it can be removed later
        builder.addMethodFilter("removeToString", toStringFilter);

        // Use reflection to obtain the internal filter list
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filtersBefore = (List<MethodFilter>) filtersField.get(builder);

        // Verify that the list grew by one (the default filter is always present)
        int sizeBeforeRemoval = filtersBefore.size();
        assertTrue("A filter should have been added", sizeBeforeRemoval > 0);

        // Act – remove the filter by name
        builder.removeMethodFilter("removeToString");

        // Retrieve the filter list again
        @SuppressWarnings("unchecked")
        List<MethodFilter> filtersAfter = (List<MethodFilter>) filtersField.get(builder);

        // Assert – the filter list size should be back to the original size (default filter only)
        assertEquals("The named filter should have been removed", sizeBeforeRemoval - 1, filtersAfter.size());

        // The default method filter should still be present (it is added by default in the builder)
        assertFalse("There should still be at least one filter after removal", filtersAfter.isEmpty());
    }
}
