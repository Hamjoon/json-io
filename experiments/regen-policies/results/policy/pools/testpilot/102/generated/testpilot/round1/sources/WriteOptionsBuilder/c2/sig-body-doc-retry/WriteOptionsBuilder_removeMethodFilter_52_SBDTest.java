package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SBDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter expects a Class<?> as its second argument; using Object.class as a generic placeholder
        MethodFilter filter = new NamedMethodFilter("test", Object.class);
        builder.addMethodFilter("test", filter);

        // Use reflection to obtain the internal methodFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(options);

        // Verify the filter is present before removal
        assertTrue("Filter should be present before removal", methodFilters.containsKey("test"));

        // Act – remove the filter by name
        builder.removeMethodFilter("test");

        // Assert – the filter is no longer in the map
        assertFalse("Filter should be removed after calling removeMethodFilter", methodFilters.containsKey("test"));
    }
}
