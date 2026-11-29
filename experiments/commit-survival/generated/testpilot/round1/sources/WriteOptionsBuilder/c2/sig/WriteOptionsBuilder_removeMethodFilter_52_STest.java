package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        builder.addMethodFilter("myFilter", mockFilter);

        // Verify the filter was added (using reflection to inspect the internal map)
        Map<String, MethodFilter> filterMap = getMethodFilterMap(builder);
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("myFilter"));

        // Act – remove the filter
        WriteOptionsBuilder returned = builder.removeMethodFilter("myFilter");

        // Assert – the builder is returned for fluent usage
        assertSame("removeMethodFilter should return the same builder instance", builder, returned);
        // The filter should no longer be present
        assertFalse("Filter map should no longer contain the removed filter", filterMap.containsKey("myFilter"));

        // Act & Assert – removing a non‑existent filter should be a no‑op and not throw
        builder.removeMethodFilter("nonExistentFilter");
        // No exception means the test passes
    }

    /**
     * Uses reflection to obtain the private {@code methodFilters} map from {@link WriteOptionsBuilder}.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFilterMap(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        return (Map<String, MethodFilter>) field.get(builder);
    }
}
