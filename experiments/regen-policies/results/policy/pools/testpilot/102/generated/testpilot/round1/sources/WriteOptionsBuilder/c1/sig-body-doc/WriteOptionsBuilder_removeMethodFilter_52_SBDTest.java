package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter dummyFilter = Mockito.mock(MethodFilter.class);
        builder.addMethodFilter("dummy", dummyFilter);

        // Use reflection to obtain the internal methodFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", methodFilters.containsKey("dummy"));
        assertSame("Stored filter should be the same instance that was added", dummyFilter, methodFilters.get("dummy"));

        // Act – remove the filter
        WriteOptionsBuilder returned = builder.removeMethodFilter("dummy");

        // Assert – the builder returned is the same instance (fluent API)
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);

        // Verify that the filter is no longer present
        assertFalse("Filter should be removed after removeMethodFilter", methodFilters.containsKey("dummy"));
    }
}
