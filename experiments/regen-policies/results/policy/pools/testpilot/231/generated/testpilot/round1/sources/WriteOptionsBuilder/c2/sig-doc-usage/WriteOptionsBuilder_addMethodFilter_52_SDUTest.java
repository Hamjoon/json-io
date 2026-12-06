package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Assert: the internal map of method filters contains the entry we added
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(builder);

        assertNotNull("Method filters map should not be null", methodFilters);
        assertTrue("Method filters map should contain the added filter name", methodFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added", mockFilter, methodFilters.get(filterName));
    }
}
