package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter and build the WriteOptions instance
        builder.addMethodFilter("myTestFilter", mockFilter);
        Object writeOptions = builder.build();   // the concrete type is WriteOptions (package‑private)

        // Assert – the internal map of method filters contains the entry we added
        Field mapField = writeOptions.getClass().getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(writeOptions);

        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added key", methodFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get("myTestFilter"));
    }
}
