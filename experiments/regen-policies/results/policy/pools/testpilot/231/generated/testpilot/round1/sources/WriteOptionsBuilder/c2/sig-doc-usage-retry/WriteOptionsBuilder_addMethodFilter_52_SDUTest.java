package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter to the builder
        builder.addMethodFilter(filterName, mockFilter);

        // The WriteOptionsBuilder does not expose the internal map directly.
        // Build the WriteOptions instance and inspect its internal state.
        WriteOptions options = builder.build();

        // Try to obtain the map via a public accessor first.
        Map<String, MethodFilter> methodFilters = null;
        try {
            // WriteOptions in json‑io provides a getter for the method‑filter map.
            // If the getter exists we use it; otherwise we fall back to reflection.
            methodFilters = (Map<String, MethodFilter>) options.getClass()
                    .getMethod("getMethodFilters")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – use reflection to reach the private field.
            Field field = options.getClass().getDeclaredField("methodFilters");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> map = (Map<String, MethodFilter>) field.get(options);
            methodFilters = map;
        }

        // Assert: the internal map of method filters contains the entry we added
        assertNotNull("Method filters map should not be null", methodFilters);
        assertTrue("Method filters map should contain the added filter name",
                methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
