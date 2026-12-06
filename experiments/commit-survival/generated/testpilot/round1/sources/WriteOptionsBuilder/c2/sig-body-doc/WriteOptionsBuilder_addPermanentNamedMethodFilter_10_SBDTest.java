package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SBDTest {

    /** Simple class used for the filter test. */
    public static class Sample {
        public void sampleMethod() { /* no‑op */ }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_METHOD_FILTERS map and clear it
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);
        baseMethodFilters.clear();

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        String filterName = "myTestFilter";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, Sample.class, "sampleMethod");

        // -----------------------------------------------------------------
        // 3. Verify that the filter was added correctly
        // -----------------------------------------------------------------
        assertTrue("BASE_METHOD_FILTERS should contain the new filter",
                baseMethodFilters.containsKey(filterName));

        MethodFilter filter = baseMethodFilters.get(filterName);
        assertNotNull("Filter instance must not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // 4. Inspect the NamedMethodFilter internals (clazz & methodName)
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // clazz field
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> clazzValue = (Class<?>) clazzField.get(namedFilter);
        assertEquals("The stored class should be Sample.class", Sample.class, clazzValue);

        // methodName field
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String methodNameValue = (String) methodField.get(namedFilter);
        assertEquals("The stored method name should be 'sampleMethod'",
                "sampleMethod", methodNameValue);
    }
}
