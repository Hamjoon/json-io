package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a fresh builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Accessor accessor) {
                // never filter – just a stub implementation
                return false;
            }
        };

        // Act – add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", filter);

        // Assert – the returned builder is the same instance (fluent chaining)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Locate the internal map that stores method filters.
        // The exact field name is not part of the public API, so we locate it reflectively.
        Field methodFilterMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("method")) {
                methodFilterMapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal method‑filter map in WriteOptionsBuilder", methodFilterMapField);
        methodFilterMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilterMap = (Map<String, MethodFilter>) methodFilterMapField.get(builder);
        assertNotNull("Method‑filter map should not be null after adding a filter", methodFilterMap);
        assertTrue("Method‑filter map should contain the added filter under its name",
                methodFilterMap.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, methodFilterMap.get("myFilter"));
    }
}
