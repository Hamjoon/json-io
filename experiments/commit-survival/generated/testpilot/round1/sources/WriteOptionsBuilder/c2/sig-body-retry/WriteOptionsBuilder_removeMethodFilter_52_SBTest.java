package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.MethodFilter;
import com.cedarsoftware.util.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Reach the private Map<String,MethodFilter> methodFilters inside WriteOptions
        Field methodFiltersField = writeOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(writeOptions);

        // Put a dummy filter into the map directly
        String filterName = "myTestFilter";
        methodFilters.put(filterName, new NamedMethodFilter(Object.class, "dummyMethod"));

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", methodFilters.containsKey(filterName));

        // Call the method under test
        WriteOptionsBuilder returnedBuilder = builder.removeMethodFilter(filterName);

        // Verify fluent API (same instance returned)
        assertSame("removeMethodFilter should return the same builder instance", builder, returnedBuilder);

        // Verify the filter has been removed
        assertFalse("Filter should be removed after calling removeMethodFilter", methodFilters.containsKey(filterName));

        // Removing a non‑existent filter should not throw and should leave the map unchanged
        int sizeBefore = methodFilters.size();
        builder.removeMethodFilter("nonExistentFilter");
        assertEquals("Map size should remain unchanged when removing a non‑existent filter", sizeBefore, methodFilters.size());
    }
}
