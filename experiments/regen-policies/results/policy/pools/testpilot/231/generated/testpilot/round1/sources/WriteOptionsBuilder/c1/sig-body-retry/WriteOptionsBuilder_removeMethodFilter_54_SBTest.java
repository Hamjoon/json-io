package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SBTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter requires the target class and the method name
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString"); // filter out the method named "toString"
        builder.addMethodFilter("myFilter", filter);

        // Use reflection to obtain the internal map of method filters
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the filter was added
        assertTrue("Filter should be present after addMethodFilter", methodFilters.containsKey("myFilter"));

        // Act – remove the filter
        builder.removeMethodFilter("myFilter");

        // Verify that the filter was removed
        assertFalse("Filter should be absent after removeMethodFilter", methodFilters.containsKey("myFilter"));
    }
}
