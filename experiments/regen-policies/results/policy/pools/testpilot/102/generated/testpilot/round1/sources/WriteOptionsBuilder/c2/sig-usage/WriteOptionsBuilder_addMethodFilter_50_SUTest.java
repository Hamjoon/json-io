package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                // never exclude – simple deterministic behaviour for the test
                return false;
            }
        };

        // Act – add the filter under a known name
        builder.addMethodFilter("myFilter", filter);

        // Assert – retrieve the internal map that stores method filters.
        // The WriteOptionsBuilder does not expose this map publicly, so we use reflection.
        Map<String, MethodFilter> methodFilterMap = null;

        // First try the expected field name
        try {
            java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
            field.setAccessible(true);
            //noinspection unchecked
            methodFilterMap = (Map<String, MethodFilter>) field.get(builder);
        } catch (NoSuchFieldException ignored) {
            // If the field name differs, fall back to searching for any Map field that holds MethodFilter values
            for (java.lang.reflect.Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(builder);
                    if (value instanceof Map) {
                        //noinspection unchecked
                        Map<?, ?> genericMap = (Map<?, ?>) value;
                        // Heuristic: check that at least one entry (if any) has a MethodFilter value
                        if (!genericMap.isEmpty()) {
                            Object sample = genericMap.values().iterator().next();
                            if (sample instanceof MethodFilter) {
                                //noinspection unchecked
                                methodFilterMap = (Map<String, MethodFilter>) genericMap;
                                break;
                            }
                        } else {
                            // Empty map – could still be the right one
                            //noinspection unchecked
                            methodFilterMap = (Map<String, MethodFilter>) genericMap;
                            break;
                        }
                    }
                }
            }
        }

        assertNotNull("The internal method filter map should be accessible via reflection", methodFilterMap);
        assertTrue("The map should contain the filter name that was added", methodFilterMap.containsKey("myFilter"));
        assertSame("The stored filter instance should be the same as the one added", filter, methodFilterMap.get("myFilter"));
    }
}
