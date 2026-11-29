package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that always excludes a method
        MethodFilter alwaysExclude = new MethodFilter() {
            @Override
            public boolean shouldExclude(java.lang.reflect.Method method) {
                return true;
            }
        };

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("alwaysExclude", alwaysExclude);

        // Assert – the builder should contain the filter under the given name.
        // The internal storage is a private Map<String,MethodFilter>.  Use reflection to verify it.
        Field mapField = null;
        Class<?> cls = builder.getClass();
        // Find the first field of type Map that holds MethodFilter values
        for (Field f : cls.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // crude check – the generic type is not retained at runtime, so we accept the first Map field
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal method‑filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(builder);

        // The map must contain the entry we added and the stored instance must be the same.
        assertTrue("Method filter map should contain the key 'alwaysExclude'", filterMap.containsKey("alwaysExclude"));
        assertSame("Stored filter should be the same instance that was added", alwaysExclude, filterMap.get("alwaysExclude"));
    }
}
