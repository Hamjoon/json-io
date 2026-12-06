package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = Mockito.mock(MethodFilter.class);

        // Act – add the filter under a specific name
        builder.addMethodFilter("myFilter", filter);

        // Assert – the builder must store the filter in its internal map
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        Object mapObj = field.get(builder);

        assertNotNull("The internal methodFilters map should not be null", mapObj);
        assertTrue("The internal methodFilters field should be a Map", mapObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapObj;

        assertEquals("Exactly one filter should have been added", 1, methodFilters.size());
        assertSame("The stored filter must be the same instance that was added",
                filter, methodFilters.get("myFilter"));
    }
}
