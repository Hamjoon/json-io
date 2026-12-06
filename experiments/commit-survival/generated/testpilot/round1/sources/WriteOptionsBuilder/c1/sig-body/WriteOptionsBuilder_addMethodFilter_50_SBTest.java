package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = org.mockito.Mockito.mock(MethodFilter.class);
        String filterName = "myFilter";

        // Act – add the filter
        builder.addMethodFilter(filterName, mockFilter);

        // Assert – use reflection to inspect the internal map
        // 1. Get the private 'options' field from WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, get the 'methodFilters' map
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map contains exactly one entry with the expected key and value
        assertEquals("Method filter map should contain exactly one entry", 1, methodFilters.size());
        assertTrue("Method filter map should contain the filter name", methodFilters.containsKey(filterName));
        assertSame("Stored filter should be the same instance that was added", mockFilter, methodFilters.get(filterName));
    }
}
