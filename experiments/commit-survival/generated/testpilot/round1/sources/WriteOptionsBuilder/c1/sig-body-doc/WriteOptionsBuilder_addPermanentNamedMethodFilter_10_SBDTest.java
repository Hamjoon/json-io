package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SBDTest {

    // a simple class whose method will be used for the filter
    public static class Dummy {
        public String hidden() { return "secret"; }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        final String filterName = "testPermanentNamedMethodFilter";

        // -----------------------------------------------------------------
        // 1) invoke the static method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, Dummy.class, "hidden");

        // -----------------------------------------------------------------
        // 2) obtain the internal map that stores the permanent filters
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) mapField.get(null);

        // -----------------------------------------------------------------
        // 3) verify that the map now contains an entry with the expected name
        // -----------------------------------------------------------------
        assertTrue("BASE_METHOD_FILTERS should contain the new filter", baseFilters.containsKey(filterName));

        MethodFilter filter = baseFilters.get(filterName);
        assertNotNull("Filter instance must not be null", filter);
        assertTrue("Filter should be a NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // 4) inspect the NamedMethodFilter internals (class & method name)
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // NamedMethodFilter keeps the target class and method name in private fields.
        // Use reflection to read them.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class must match the one supplied", Dummy.class, storedClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String storedMethodName = (String) methodField.get(namedFilter);
        assertEquals("Stored method name must match the one supplied", "hidden", storedMethodName);

        // -----------------------------------------------------------------
        // 5) clean‑up – remove the test entry so other tests are not affected
        // -----------------------------------------------------------------
        baseFilters.remove(filterName);
        assertFalse("Filter should be removed after clean‑up", baseFilters.containsKey(filterName));
    }
}
