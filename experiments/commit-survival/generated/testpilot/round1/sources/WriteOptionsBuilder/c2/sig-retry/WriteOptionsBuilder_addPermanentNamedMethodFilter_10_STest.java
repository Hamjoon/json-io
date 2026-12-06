package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_STest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – define a unique filter name, target class and method name
        // -----------------------------------------------------------------
        final String filterName = "myTestFilter";
        final Class<?> targetClass = String.class;
        final String targetMethod = "length";

        // -----------------------------------------------------------------
        // Act – register the permanent named method filter
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, targetMethod);

        // -----------------------------------------------------------------
        // Assert – the internal static map now contains the filter
        // -----------------------------------------------------------------
        // The WriteOptionsBuilder keeps a private static Map<String,MethodFilter>
        // called 'namedMethodFilters'.  We reach into it via reflection.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("namedMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) mapField.get(null);

        assertNotNull("The namedMethodFilters map should not be null", map);
        assertTrue("The map should contain the newly added filter", map.containsKey(filterName));

        MethodFilter filter = map.get(filterName);
        assertTrue("The stored filter must be a NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Verify the internal state of the NamedMethodFilter via reflection
        Field nameField = NamedMethodFilter.class.getDeclaredField("name");
        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        nameField.setAccessible(true);
        classField.setAccessible(true);
        methodField.setAccessible(true);

        assertEquals("Filter name should match", filterName, nameField.get(namedFilter));
        assertEquals("Filter class should match", targetClass, classField.get(namedFilter));
        assertEquals("Filter method name should match", targetMethod, methodField.get(namedFilter));

        // -----------------------------------------------------------------
        // Additional behaviour check – the filter should accept a Method
        // that matches the class and method, and reject others.
        // -----------------------------------------------------------------
        // Matching method (String.length())
        Method matchingMethod = targetClass.getMethod(targetMethod);
        assertTrue("Filter must accept matching method", namedFilter.accept(matchingMethod));

        // Non‑matching method (String.isEmpty())
        Method nonMatchingMethod = targetClass.getMethod("isEmpty");
        assertFalse("Filter must reject non‑matching method", namedFilter.accept(nonMatchingMethod));

        // Method from a different class (Integer.toString())
        Method otherClassMethod = Integer.class.getMethod("toString");
        assertFalse("Filter must reject method from a different class", namedFilter.accept(otherClassMethod));
    }
}
