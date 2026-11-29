package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple method filter that matches "toString"
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // NamedMethodFilter requires the target class and the method name
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // Act – add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addMethodFilter("testFilter", filter);

        // Assert – the builder returns itself
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Assert – the internal map of method filters now contains the entry we added.
        // The exact field name is not part of the public API, so we locate the first Map field.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map that stores method filters", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilterMap = (Map<String, MethodFilter>) mapField.get(builder);
        assertTrue("Method filter map should contain the added filter name", methodFilterMap.containsKey("testFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilterMap.get("testFilter"));
    }
}
