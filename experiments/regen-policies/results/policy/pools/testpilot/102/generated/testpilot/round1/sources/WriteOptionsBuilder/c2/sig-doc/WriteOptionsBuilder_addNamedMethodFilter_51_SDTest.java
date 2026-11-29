package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SDTest {

    // Simple class used for the filter test
    public static class SampleClass {
        public String getValue() { return "value"; }
        public String otherMethod() { return "other"; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a named method filter for SampleClass.getValue()
        builder.addNamedMethodFilter("myFilter", SampleClass.class, "getValue");

        // Use reflection to obtain the internal list of MethodFilters
        Field filtersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                // we expect a List<MethodFilter> field; verify generic type via name heuristic
                if (f.getName().toLowerCase().contains("method") && f.getName().toLowerCase().contains("filter")) {
                    filtersField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the method filter list field in WriteOptionsBuilder", filtersField);
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) filtersField.get(builder);

        // Assert – the list now contains exactly one filter and it is a NamedMethodFilter with the expected data
        assertThat("Method filter list should contain exactly one filter after addition",
                methodFilters, hasSize(1));

        MethodFilter filter = methodFilters.get(0);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Verify the internal state of the NamedMethodFilter
        // The NamedMethodFilter does not expose public getters, so we inspect its private fields
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");

        nameField.setAccessible(true);
        classField.setAccessible(true);
        methodField.setAccessible(true);

        String filterName = (String) nameField.get(namedFilter);
        Class<?> filterClass = (Class<?>) classField.get(namedFilter);
        String filterMethodName = (String) methodField.get(namedFilter);

        assertEquals("Filter name should match the one supplied", "myFilter", filterName);
        assertEquals("Filter class should match the one supplied", SampleClass.class, filterClass);
        assertEquals("Filter method name should match the one supplied", "getValue", filterMethodName);
    }
}
