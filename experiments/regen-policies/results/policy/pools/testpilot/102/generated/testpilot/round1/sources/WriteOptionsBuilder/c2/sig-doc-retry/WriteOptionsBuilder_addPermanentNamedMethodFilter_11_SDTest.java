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

        // --------------------------------------------------------------
        // Locate the private static map that stores permanent method filters.
        // The exact field name may vary between library versions, so we
        // search for a static Map field whose name contains the words
        // "PERMANENT" and "FILTER".
        // --------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && f.getName().toUpperCase().contains("PERMANENT")
                && f.getName().toUpperCase().contains("FILTER")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent method filters map field", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters =
                (Map<String, MethodFilter>) mapField.get(null);

        // Assert – the map contains the newly added filter
        assertTrue("Permanent filter map should contain the added filter name",
                permanentFilters.containsKey(filterName));

        MethodFilter filter = permanentFilters.get(filterName);
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filter instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter via reflection
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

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
