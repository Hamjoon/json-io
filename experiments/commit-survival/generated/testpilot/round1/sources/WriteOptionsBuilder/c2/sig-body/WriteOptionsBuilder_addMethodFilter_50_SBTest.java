package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addMethodFilter_50_SBTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = Mockito.mock(MethodFilter.class);

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state of the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a Map<String,MethodFilter> called methodFilters
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the filter was stored correctly
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("myFilter"));
    }
}
