package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SBDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and inject a named MethodFilter via reflection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'methodFilters' map inside the options object
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Put a mock filter with a known name
        String filterName = "filterToRemove";
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        methodFilters.put(filterName, mockFilter);

        // Verify the filter is present before removal
        assertTrue("Pre‑condition failed: filter should be present", methodFilters.containsKey(filterName));

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.removeMethodFilter(filterName);

        // Assert – the builder returns itself for chaining
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);

        // The filter should have been removed from the internal map
        assertFalse("Filter should have been removed", methodFilters.containsKey(filterName));
    }
}
