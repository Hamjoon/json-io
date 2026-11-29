package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myFilter";

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addMethodFilter(filterName, mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, inspect the 'methodFilters' map
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map contains exactly the filter we added
        assertEquals("There should be exactly one method filter registered", 1, methodFilters.size());
        assertTrue("The filter name should be present in the map", methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
