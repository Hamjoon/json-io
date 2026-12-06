package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_SDTest {

    /**
     * Verify that {@code WriteOptionsBuilder.addPermanentNamedMethodFilter} registers a
     * {@link NamedMethodFilter} in the internal permanent method‑filter map and that the
     * filter behaves as expected (filters the named method, lets other methods pass).
     */
    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the static permanent‑method‑filter map inside WriteOptionsBuilder
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && Modifier.isStatic(f.getModifiers())
                    && f.getName().toUpperCase().contains("METHOD")
                    && f.getName().toUpperCase().contains("FILTER")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent method‑filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentMap = (Map<String, MethodFilter>) mapField.get(null);
        // Ensure a clean slate for the test
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 2. Register a permanent named method filter
        // -----------------------------------------------------------------
        final String filterName = "myTestFilter";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, Sample.class, "sampleMethod");

        // -----------------------------------------------------------------
        // 3. Verify the map now contains exactly one entry with the correct key
        // -----------------------------------------------------------------
        assertEquals("Permanent map should contain exactly one filter", 1, permanentMap.size());
        assertTrue("Map should contain the filter under the supplied name", permanentMap.containsKey(filterName));

        MethodFilter filter = permanentMap.get(filterName);
        assertNotNull("Retrieved filter must not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // 4. Validate the internal state of the NamedMethodFilter via reflection
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;
        // NamedMethodFilter stores the target class and method name in private fields.
        // Use reflection to read them.
        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> storedClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Stored class should match the supplied class", Sample.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the supplied name", "sampleMethod", storedMethodName);

        // -----------------------------------------------------------------
        // 5. Verify filter behaviour: it should filter the named method only
        // -----------------------------------------------------------------
        Method sampleMethod = Sample.class.getMethod("sampleMethod");
        Method otherMethod = Sample.class.getMethod("otherMethod");

        // The filter returns true when the method should be filtered out.
        assertTrue("The filter must reject the method it was created for",
                namedFilter.filter(sampleMethod));
        assertFalse("The filter must allow other methods",
                namedFilter.filter(otherMethod));
    }

    // -----------------------------------------------------------------
    // Helper class used for the test – a simple POJO with two methods.
    // -----------------------------------------------------------------
    public static class Sample {
        public String sampleMethod() {
            return "filtered";
        }

        public String otherMethod() {
            return "allowed";
        }
    }
}
