package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act: add the filter to a new builder and build the WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter("myTestFilter", mockFilter);
        WriteOptions options = builder.build();   // <-- obtain the concrete options object

        // Use reflection to obtain the private map that stores method filters inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) field.get(options);

        // Assert: the map contains the filter under the correct name and the instance matches
        assertNotNull("Method filter map should not be null", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myTestFilter"));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myTestFilter"));
    }
}
