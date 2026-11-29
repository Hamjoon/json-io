package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDUTest {

    @Test
    public void testAddMethodFilter() {
        // Arrange: create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter dummyFilter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                // never exclude – the logic is irrelevant for this test
                return false;
            }
        };

        // Act: add the filter to the builder and build the WriteOptions
        builder.addMethodFilter("dummy", dummyFilter);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain the filter under the given name
        Map<String, MethodFilter> methodFilters = options.getMethodFilters();
        assertNotNull("Method filter map should not be null", methodFilters);
        assertTrue("Method filter map should contain the key 'dummy'", methodFilters.containsKey("dummy"));
        assertSame("The stored filter should be the same instance that was added", dummyFilter, methodFilters.get("dummy"));
    }
}
