package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addMethodFilter_52_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a fresh builder and a simple method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter requires the target class and the method name
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addMethodFilter("testFilter", filter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal map that stores method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the map contains the newly added filter under the correct name
        assertThat("methodFilters map should contain the added filter name",
                methodFilters.keySet(), hasItem("testFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, methodFilters.get("testFilter"));
    }
}
