package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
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

        // Use reflection to obtain the internal methodFilters map from WriteOptions
        Field field = WriteOptions.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(options);

        // Assert – the map contains the filter under the correct name and the exact instance we added
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
