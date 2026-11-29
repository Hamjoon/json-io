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

        // Assert – the internal methodFilters map contains the expected filter
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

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
