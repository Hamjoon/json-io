package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public void sampleMethod() {}
        public void otherMethod() {}
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a named method filter that should match Sample.sampleMethod()
        String filterName = "myFilter";
        builder.addNamedMethodFilter(filterName, Sample.class, "sampleMethod");

        // Use reflection to obtain the internal map of method filters
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Assert – the map contains the filter under the given name
        assertNotNull("Method filter map should not be null", methodFilters);
        assertTrue("Method filter map should contain the added filter name", methodFilters.containsKey(filterName));

        // Retrieve the filter and verify its type
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull("Retrieved filter should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Prepare Method objects for testing the filter logic
        Method matchingMethod = Sample.class.getDeclaredMethod("sampleMethod");
        Method nonMatchingMethod = Sample.class.getDeclaredMethod("otherMethod");

        // The filter should accept the matching method and reject the other one
        assertTrue("Filter should accept the method with the specified name",
                filter.accept(matchingMethod));
        assertFalse("Filter should reject a method with a different name",
                filter.accept(nonMatchingMethod));
    }
}
