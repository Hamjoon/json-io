package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Create a NamedMethodFilter with a known name
        NamedMethodFilter testFilter = new NamedMethodFilter("myTestFilter", (Method m) -> true);

        // Access the private method filter list inside WriteOptionsBuilder
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filterList = (List<MethodFilter>) filtersField.get(builder);

        // Ensure the list is initially non‑null
        assertNotNull("Method filter list should be instantiated", filterList);

        // Add the test filter directly to the list (simulating a user‑added filter)
        filterList.add(testFilter);
        assertTrue("Filter list should contain the added filter", filterList.contains(testFilter));

        // Invoke the method under test
        builder.removeMethodFilter("myTestFilter");

        // Verify that the filter has been removed from the internal list
        assertFalse("Filter list should no longer contain the removed filter", filterList.contains(testFilter));
    }
}
