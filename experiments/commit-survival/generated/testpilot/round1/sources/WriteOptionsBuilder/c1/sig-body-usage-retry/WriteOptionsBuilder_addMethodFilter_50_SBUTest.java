package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that always returns true
        // MethodFilter's functional method takes (Method method, Object target)
        MethodFilter alwaysTrueFilter = (method, target) -> true;

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter("alwaysTrue", alwaysTrueFilter);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Inside WriteOptions, the map of method filters is stored in a private field named "methodFilters"
        Field methodFiltersField = writeOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(writeOptions);

        // Assert – the map contains the filter we added under the correct name
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'alwaysTrue'", methodFilters.containsKey("alwaysTrue"));
        assertSame("The stored filter should be the same instance that was added",
                alwaysTrueFilter, methodFilters.get("alwaysTrue"));

        // Add a second filter with the same name to verify that it overwrites the previous entry
        MethodFilter alwaysFalseFilter = (method, target) -> false;
        builder.addMethodFilter("alwaysTrue", alwaysFalseFilter);

        // Re‑read the map (the same map instance is used, so we can reuse the reference)
        assertEquals("Only one entry should exist for the key 'alwaysTrue' after overwrite",
                1, methodFilters.size());
        assertSame("The filter should have been overwritten with the new instance",
                alwaysFalseFilter, methodFilters.get("alwaysTrue"));
    }
}
