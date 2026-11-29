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
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter dummyFilter = Mockito.mock(MethodFilter.class);
        builder.addMethodFilter("dummy", dummyFilter);

        // Use reflection to obtain the internal methodFilters map
        // WriteOptionsBuilder holds a private field 'options' of type WriteOptions
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // WriteOptions holds a private field 'methodFilters' of type Map<String, MethodFilter>
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) filtersField.get(options);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", methodFilters.containsKey("dummy"));
        assertSame("Stored filter should be the same instance", dummyFilter, methodFilters.get("dummy"));

        // Act: remove the filter by name
        builder.removeMethodFilter("dummy");

        // Assert: the filter is no longer present
        assertFalse("Filter should be removed after removeMethodFilter call", methodFilters.containsKey("dummy"));
    }
}
