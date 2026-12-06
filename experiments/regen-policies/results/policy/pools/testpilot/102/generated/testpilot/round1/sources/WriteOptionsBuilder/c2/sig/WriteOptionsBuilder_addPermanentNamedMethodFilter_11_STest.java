package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_STest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the private static map that holds permanent method
        // filters.  The field name is taken from the json‑io source (as of
        // version 4.x) – if the implementation changes the test will fail,
        // which is appropriate because the contract of the static method has
        // changed.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Preserve any existing entry with the same key so the test does not
        // leave side‑effects for other tests.
        final String filterKey = "testPermanentNamedMethodFilter";
        MethodFilter previous = permanentFilters.remove(filterKey);

        try {
            // -----------------------------------------------------------------
            // Act – add a permanent named method filter for java.lang.String
            // -----------------------------------------------------------------
            WriteOptionsBuilder.addPermanentNamedMethodFilter(filterKey, String.class, "toString");

            // -----------------------------------------------------------------
            // Assert – the map now contains the entry and it is a NamedMethodFilter
            // -----------------------------------------------------------------
            assertTrue("Permanent filter map should contain the new key", permanentFilters.containsKey(filterKey));

            MethodFilter filter = permanentFilters.get(filterKey);
            assertNotNull("Filter instance should not be null", filter);
            assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

            NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

            // Verify the internal state of the NamedMethodFilter via reflection
            Field nameField = NamedMethodFilter.class.getDeclaredField("name");
            nameField.setAccessible(true);
            String actualName = (String) nameField.get(namedFilter);
            assertEquals("Filter name should match the supplied name", filterKey, actualName);

            Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            Class<?> actualClass = (Class<?>) clazzField.get(namedFilter);
            assertEquals("Filter class should match the supplied class", String.class, actualClass);

            Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
            methodNameField.setAccessible(true);
            String actualMethodName = (String) methodNameField.get(namedFilter);
            assertEquals("Filter method name should match the supplied method name", "toString", actualMethodName);
        } finally {
            // -----------------------------------------------------------------
            // Clean‑up – restore any previous state to avoid polluting other tests
            // -----------------------------------------------------------------
            if (previous != null) {
                permanentFilters.put(filterKey, previous);
            } else {
                permanentFilters.remove(filterKey);
            }
        }
    }
}
