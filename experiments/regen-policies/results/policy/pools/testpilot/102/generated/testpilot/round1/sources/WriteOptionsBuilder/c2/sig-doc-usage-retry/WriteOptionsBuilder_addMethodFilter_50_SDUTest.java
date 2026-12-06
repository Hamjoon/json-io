package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter dummyFilter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                // never exclude – the logic is irrelevant for this test
                return false;
            }
        };

        // Act: add the filter to the builder and build the WriteOptions
        builder.addMethodFilter("dummy", dummyFilter);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain the filter under the given name
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) getPrivateField(options, "methodFilters");

        assertNotNull("Method filter map should not be null", methodFilters);
        assertTrue("Method filter map should contain the key 'dummy'", methodFilters.containsKey("dummy"));
        assertSame("The stored filter should be the same instance that was added",
                dummyFilter, methodFilters.get("dummy"));
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
