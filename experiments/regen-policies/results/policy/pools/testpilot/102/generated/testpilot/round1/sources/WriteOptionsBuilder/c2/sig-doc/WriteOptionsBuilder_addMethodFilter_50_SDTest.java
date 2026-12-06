package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a fresh builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter under a known name
        WriteOptionsBuilder returned = builder.addMethodFilter("myTestFilter", mockFilter);

        // Assert – the builder should be returned for fluent usage
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores method filters.
        // The field name in the current implementation is "methodFilters".
        // If the implementation changes, we also try a fallback name "methodFilterMap".
        Map<String, MethodFilter> filterMap;
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
            field.setAccessible(true);
            //noinspection unchecked
            filterMap = (Map<String, MethodFilter>) field.get(builder);
        } catch (NoSuchFieldException e) {
            // fallback for possible alternative field name
            Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilterMap");
            field.setAccessible(true);
            //noinspection unchecked
            filterMap = (Map<String, MethodFilter>) field.get(builder);
        }

        // Verify that the map is not null and contains the expected entry
        assertNotNull("Internal method filter map should not be null", filterMap);
        assertTrue("Method filter map should contain the added filter name",
                filterMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myTestFilter"));
    }
}
