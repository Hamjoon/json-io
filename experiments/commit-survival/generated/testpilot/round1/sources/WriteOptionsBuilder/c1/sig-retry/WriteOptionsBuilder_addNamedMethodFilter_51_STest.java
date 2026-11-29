package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.util.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_STest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a named method filter
        WriteOptionsBuilder returned = builder.addNamedMethodFilter("myFilter", String.class, "length");

        // Verify that the builder returns itself (fluent API)
        assertSame("addNamedMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores method filters.
        // The field name in the current json‑io implementation is "methodFilters".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // The map must contain the filter we just added.
        assertNotNull("Method filter map should not be null", methodFilters);
        assertTrue("Method filter map should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));

        // Retrieve the filter and verify its type.
        MethodFilter filter = methodFilters.get("myFilter");
        assertNotNull("Filter retrieved from map should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter via reflection.
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // The NamedMethodFilter stores the name, target class and method name in private fields.
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(namedFilter);
        assertEquals("Filter name should match the one supplied", "myFilter", actualName);

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> actualClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Filter class should match the one supplied", String.class, actualClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String actualMethodName = (String) methodField.get(namedFilter);
        assertEquals("Filter method name should match the one supplied", "length", actualMethodName);
    }
}
