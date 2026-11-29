package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SBDTest {

    // Simple POJO used for the filter test
    public static class SampleClass {
        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myFilter";
        Class<?> clazz = SampleClass.class;
        String methodName = "getValue";

        // Act
        builder.addNamedMethodFilter(filterName, clazz, methodName);

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field inside the builder
        // and then the 'methodFilters' map inside the options object.
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // The 'options' object is expected to have a field named 'methodFilters'
        Field methodFiltersField = optionsObj.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> methodFilters = (Map<String, ?>) methodFiltersField.get(optionsObj);

        // Assert that the map contains the filter we added
        assertTrue("methodFilters should contain the added filter name",
                methodFilters.containsKey(filterName));

        Object filterObj = methodFilters.get(filterName);
        assertNotNull("Filter object should not be null", filterObj);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filterObj instanceof NamedMethodFilter);

        // Verify that the NamedMethodFilter holds the correct class and method name
        NamedMethodFilter namedFilter = (NamedMethodFilter) filterObj;

        // NamedMethodFilter stores the target class and method name in private fields.
        // Access them via reflection.
        Field targetClassField = NamedMethodFilter.class.getDeclaredField("clazz");
        targetClassField.setAccessible(true);
        Class<?> targetClass = (Class<?>) targetClassField.get(namedFilter);
        assertEquals("NamedMethodFilter should hold the correct target class",
                clazz, targetClass);

        Field targetMethodField = NamedMethodFilter.class.getDeclaredField("methodName");
        targetMethodField.setAccessible(true);
        String targetMethodName = (String) targetMethodField.get(namedFilter);
        assertEquals("NamedMethodFilter should hold the correct method name",
                methodName, targetMethodName);
    }
}
