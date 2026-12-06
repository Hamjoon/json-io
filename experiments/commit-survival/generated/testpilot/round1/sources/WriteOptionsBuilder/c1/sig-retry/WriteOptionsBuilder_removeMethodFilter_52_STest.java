package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a method filter with a name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter("myTestFilter", method -> method.getName().equals("getSecret"));

        // Verify the filter was added
        Map<String, MethodFilter> beforeRemoval = getMethodFilters(builder);
        assertTrue("Filter should be present after addition", beforeRemoval.containsKey("myTestFilter"));

        // Act – remove the filter by name
        builder.removeMethodFilter("myTestFilter");

        // Assert – the filter map no longer contains a filter with that name
        Map<String, MethodFilter> afterRemoval = getMethodFilters(builder);
        assertFalse("Filter should be removed", afterRemoval.containsKey("myTestFilter"));
    }

    /**
     * Helper that uses reflection to obtain the internal map of method filters from the builder.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFilters(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        return (Map<String, MethodFilter>) field.get(builder);
    }
}
