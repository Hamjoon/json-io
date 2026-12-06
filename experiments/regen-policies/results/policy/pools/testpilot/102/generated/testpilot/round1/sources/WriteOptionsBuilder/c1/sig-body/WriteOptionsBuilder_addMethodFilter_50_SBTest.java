package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act – add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returnedBuilder = builder.addMethodFilter(filterName, mockFilter);

        // Assert – the returned builder should be the same instance (fluent)
        assertSame("addMethodFilter should return the same builder instance", builder, returnedBuilder);

        // Build the WriteOptions to inspect the internal map
        WriteOptions options = builder.build();

        // Use reflection to obtain the private 'methodFilters' map from WriteOptions
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map contains the filter under the correct name
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter name",
                methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get(filterName));
    }
}
