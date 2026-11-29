package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_SDTest {

    /** Simple class used for the filter target. */
    public static class Sample {
        public String hello() { return "hi"; }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Arrange – name, class and method to be filtered
        final String filterName = "myTestFilter";
        final Class<?> targetClass = Sample.class;
        final String methodName = "hello";

        // Act – add the permanent named method filter
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);

        // Use reflection to obtain the private static map that stores permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Assert – the map contains the newly added filter
        assertTrue("Permanent filter map should contain the added filter name",
                permanentFilters.containsKey(filterName));

        MethodFilter filter = permanentFilters.get(filterName);
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filter instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // NamedMethodFilter does not expose its fields, so we inspect them via reflection
        Field nameField = NamedMethodFilter.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(namedFilter);
        assertEquals("Filter name should match", filterName, actualName);

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> actualClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Filter class should match", targetClass, actualClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String actualMethodName = (String) methodField.get(namedFilter);
        assertEquals("Filter method name should match", methodName, actualMethodName);

        // Clean‑up – remove the test entry so it does not affect other tests
        permanentFilters.remove(filterName);
    }
}
