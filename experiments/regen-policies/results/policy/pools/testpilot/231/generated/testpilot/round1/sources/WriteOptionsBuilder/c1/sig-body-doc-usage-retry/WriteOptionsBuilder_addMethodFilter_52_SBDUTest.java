package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act – add the filter to the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter(filterName, mockFilter);
        WriteOptions options = builder.build();

        // Obtain the internal methodFilters map via the public accessor (if present)
        // WriteOptions exposes the map through getMethodFilters(); if that method does not exist,
        // fall back to reflection on the actual field name used in the current library version.
        Map<String, MethodFilter> methodFilters;
        try {
            // Preferred: use the public getter
            methodFilters = options.getMethodFilters();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: reflectively access the field (covers older library versions)
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("methodFilters");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> map = (Map<String, MethodFilter>) field.get(options);
            methodFilters = map;
        }

        // Assert – the map contains the filter under the correct name and the exact instance we added
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
