package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addNamedMethodFilter(String, Class, String)}.
 */
public class WriteOptionsBuilder_addNamedMethodFilter_51_SBDTest {

    /** Simple bean used for the test. */
    public static class Sample {
        private int value = 42;
        public int getValue() { return value; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a named method filter that should exclude Sample#getValue()
        builder.addNamedMethodFilter("excludeGetValue", Sample.class, "getValue");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a map called 'methodFilters'
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert that the filter was added with the correct name
        assertThat("methodFilters should contain the added filter name",
                methodFilters, Matchers.hasKey("excludeGetValue"));

        MethodFilter filter = methodFilters.get("excludeGetValue");
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filter instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter (class and method name)
        Field clazzField = filter.getClass().getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> filteredClass = (Class<?>) clazzField.get(filter);
        assertEquals("Filtered class should be Sample", Sample.class, filteredClass);

        Field methodNameField = filter.getClass().getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String filteredMethodName = (String) methodNameField.get(filter);
        assertEquals("Filtered method name should be 'getValue'", "getValue", filteredMethodName);
    }
}
