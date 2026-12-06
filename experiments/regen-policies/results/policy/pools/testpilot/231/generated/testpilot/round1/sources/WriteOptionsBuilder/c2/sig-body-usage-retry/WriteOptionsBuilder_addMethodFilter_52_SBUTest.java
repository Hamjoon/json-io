package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter and build the WriteOptions instance
        builder.addMethodFilter("myFilter", mockFilter);
        WriteOptions options = builder.build();

        // Use reflection to obtain the private 'methodFilters' map from the builder
        // (the map lives in WriteOptionsBuilder, not in WriteOptions)
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(builder);

        // Assert – the map contains the filter under the correct name and the same instance is stored
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, methodFilters.get("myFilter"));
    }
}
