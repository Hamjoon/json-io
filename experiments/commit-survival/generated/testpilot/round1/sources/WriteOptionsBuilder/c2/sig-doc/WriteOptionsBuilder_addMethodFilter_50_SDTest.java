package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a fresh builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Method method) {
                // filter out any method named "getSecret"
                return "getSecret".equals(method.getName());
            }
        };

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addMethodFilter("testFilter", filter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(builder);

        // Verify that the filter was stored under the correct name and that the instance matches
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("testFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, filterMap.get("testFilter"));
    }
}
