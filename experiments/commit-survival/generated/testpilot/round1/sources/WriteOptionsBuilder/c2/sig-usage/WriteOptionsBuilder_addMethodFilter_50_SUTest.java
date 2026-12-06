package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter implementation
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                // exclude nothing – just a placeholder
                return false;
            }
        };

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert – the builder should be returned (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to locate the internal map that stores method filters.
        // The exact field name is not part of the public API, so we search for a Map field.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the map should contain our filter name after the call,
                // so we pick the first Map field we find.
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal method‑filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilterMap = (Map<String, MethodFilter>) mapField.get(builder);
        assertNotNull("The method‑filter map should not be null", methodFilterMap);
        assertTrue("The map should contain the added filter name", methodFilterMap.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added", filter, methodFilterMap.get("myFilter"));
    }
}
