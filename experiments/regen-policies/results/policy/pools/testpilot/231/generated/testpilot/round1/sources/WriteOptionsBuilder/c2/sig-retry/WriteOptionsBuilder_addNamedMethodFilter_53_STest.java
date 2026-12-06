package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_STest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a named method filter for java.lang.String.toString()
        String filterName = "myStringToStringFilter";
        Class<?> targetClass = String.class;
        String methodName = "toString";
        builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // -----------------------------------------------------------------
        // Retrieve the internal map that stores the named method filters.
        // The implementation detail changed – the field is now called
        // "namedMethodFilters".  To keep the test robust we first try to call
        // a public accessor (if it exists) and, failing that, fall back to
        // reflection on the expected field name.
        // -----------------------------------------------------------------
        Map<String, MethodFilter> methodFilters = null;

        // 1) Try a public getter (newer versions expose it)
        try {
            Method getter = WriteOptionsBuilder.class.getMethod("getNamedMethodFilters");
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> map = (Map<String, MethodFilter>) getter.invoke(builder);
            methodFilters = map;
        } catch (NoSuchMethodException ignored) {
            // ignore – continue to reflection path
        }

        // 2) If no getter, look for the private field "namedMethodFilters"
        if (methodFilters == null) {
            Field mapField = WriteOptionsBuilder.class.getDeclaredField("namedMethodFilters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> map = (Map<String, MethodFilter>) mapField.get(builder);
            methodFilters = map;
        }

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        assertNotNull("Method filter map should have been retrieved", methodFilters);
        assertTrue("Method filter map should contain the added filter name",
                methodFilters.containsKey(filterName));

        // Retrieve the filter object and verify its type.
        MethodFilter filterObj = methodFilters.get(filterName);
        assertNotNull("Filter object should not be null", filterObj);
        assertTrue("Filter should be an instance of NamedMethodFilter",
                filterObj instanceof NamedMethodFilter);

        // Verify the internal state of the NamedMethodFilter (target class and method name).
        NamedMethodFilter namedFilter = (NamedMethodFilter) filterObj;

        // The NamedMethodFilter stores the target class and method name in private fields.
        // Access them via reflection.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", targetClass, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", methodName, storedMethodName);
    }
}
