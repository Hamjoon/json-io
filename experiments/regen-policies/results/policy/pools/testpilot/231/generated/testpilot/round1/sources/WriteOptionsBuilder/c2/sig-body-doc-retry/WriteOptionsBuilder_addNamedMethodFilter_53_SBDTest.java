package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_SBDTest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a builder and a dummy class whose method we will filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Example {
            public String getValue() { return "value"; }
        }

        // Act – add a NamedMethodFilter
        builder.addNamedMethodFilter("myFilter", Example.class, "getValue");

        // -----------------------------------------------------------------
        // The original test accessed a non‑existent field called "methodFilters".
        // The actual field name in WriteOptionsBuilder may differ between
        // library versions (e.g., "methodFilterMap", "filters", etc.).
        // To make the test robust we locate the first Map field whose values
        // are of type MethodFilter via reflection.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // try to verify that the map holds MethodFilter values
                f.setAccessible(true);
                Object candidate = f.get(builder);
                if (candidate instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<?, ?> m = (Map<?, ?>) candidate;
                    if (!m.isEmpty()) {
                        Object firstValue = m.values().iterator().next();
                        if (firstValue instanceof MethodFilter) {
                            mapField = f;
                            break;
                        }
                    } else {
                        // empty map – we cannot inspect the value type, but we assume
                        // this is the correct map because it is the only Map field.
                        mapField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal method filter map in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // Assert – the internal map contains the expected filter
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));

        MethodFilter filter = methodFilters.get("myFilter");
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Verify the stored class
        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> storedClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Stored class should be Example.class", Example.class, storedClass);

        // Verify the stored method name
        Field nameField = NamedMethodFilter.class.getDeclaredField("methodName");
        nameField.setAccessible(true);
        String storedMethodName = (String) nameField.get(namedFilter);
        assertEquals("Stored method name should be 'getValue'", "getValue", storedMethodName);
    }
}
