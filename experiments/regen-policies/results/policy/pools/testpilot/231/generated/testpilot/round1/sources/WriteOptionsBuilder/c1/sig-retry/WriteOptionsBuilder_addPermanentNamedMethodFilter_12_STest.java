package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_STest {

    // Simple class used for the test
    public static class SampleClass {
        public void hiddenMethod() { }
        public void visibleMethod() { }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Name of the filter to add
        final String filterName = "testFilter";

        // Ensure a clean state before the test
        clearPermanentFilterIfExists(filterName);

        // Call the method under test
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, SampleClass.class, "hiddenMethod");

        // Access the private static map that holds permanent method filters
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) getStaticField(
                WriteOptionsBuilder.class,
                "PERMANENT_METHOD_FILTERS"
        );

        // Verify that the filter was added
        assertTrue("Permanent filter map should contain the new filter", permanentFilters.containsKey(filterName));

        MethodFilter filter = permanentFilters.get(filterName);
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Obtain Method objects for the two methods in SampleClass
        Method hidden = SampleClass.class.getMethod("hiddenMethod");
        Method visible = SampleClass.class.getMethod("visibleMethod");

        // The filter should reject the hiddenMethod and accept the visibleMethod
        // MethodFilter extends Predicate<Method>, so we use test(...)
        assertFalse("NamedMethodFilter should reject the method it was configured for",
                filter.test(hidden));
        assertTrue("NamedMethodFilter should accept other methods",
                filter.test(visible));

        // Clean up: remove the filter so it does not affect other tests
        permanentFilters.remove(filterName);
    }

    /**
     * Helper to read a private static field via reflection.
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        java.lang.reflect.Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Helper to ensure the test starts with a clean state.
     */
    private static void clearPermanentFilterIfExists(String filterName) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) getStaticField(
                WriteOptionsBuilder.class,
                "PERMANENT_METHOD_FILTERS"
        );
        if (permanentFilters != null) {
            permanentFilters.remove(filterName);
        }
    }
}
