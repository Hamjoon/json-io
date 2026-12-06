package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /**
     * Public methods of {@link NamedMethodFilter}:
     * <ul>
     *   <li>NamedMethodFilter(Class<?> clazz, String methodName)</li>
     *   <li>boolean filter(Class<?> clazz, String methodName)</li>
     * </ul>
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testFilterMatchesExactly() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertTrue("Filter should return true for exact class and method name match",
                filter.filter(String.class, "toString"));
    }

    @Test
    public void testFilterDifferentClass() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should return false when class differs",
                filter.filter(Long.class, "intValue"));
    }

    @Test
    public void testFilterDifferentMethodName() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should return false when method name differs",
                filter.filter(Integer.class, "toString"));
    }

    @Test
    public void testFilterBothDifferent() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should return false when both class and method name differ",
                filter.filter(String.class, "substring"));
    }

    @Test
    public void testFilterNullMethodParameter() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        // Passing null as methodName to filter – should safely return false (no NPE)
        assertFalse("Filter should return false when methodName argument is null",
                filter.filter(Integer.class, null));
    }

    @Test
    public void testFilterNullClassParameter() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        // Passing null as clazz to filter – equals on non‑null object returns false
        assertFalse("Filter should return false when clazz argument is null",
                filter.filter(null, "intValue"));
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorNullClass() {
        // The constructor accepts null, but later calling filter will cause NPE
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // Trigger the NPE by invoking filter
        filter.filter(String.class, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullMethodName() {
        // The constructor accepts null, but later calling filter will cause NPE
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // Trigger the NPE by invoking filter
        filter.filter(String.class, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWhenThisClassIsNull() {
        // Directly construct with a null class to verify filter throws NPE on this.clazz.equals(...)
        NamedMethodFilter filter = new NamedMethodFilter(null, "method");
        // Even with null arguments, the first equals call will NPE
        filter.filter(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWhenThisMethodNameIsNull() {
        // Directly construct with a null method name to verify filter throws NPE on this.methodName.equals(...)
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // The second equals call will NPE
        filter.filter(String.class, null);
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks
    // ----------------------------------------------------------------------

    @Test
    public void testFilterIsCaseSensitive() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("Method name comparison should be case‑sensitive",
                filter.filter(String.class, "ToString"));
    }

    @Test
    public void testFilterWithSubclassClassParameter() {
        // Using a subclass instance should not match because Class objects are compared by identity
        NamedMethodFilter filter = new NamedMethodFilter(Number.class, "intValue");
        assertFalse("Filter should not match subclass class objects",
                filter.filter(Integer.class, "intValue"));
    }

    @Test
    public void testFilterWithSameClassDifferentClassLoader() throws Exception {
        // Load the same class via a different class loader to ensure identity check fails
        ClassLoader parent = NamedMethodFilter.class.getClassLoader();
        ClassLoader child = new java.net.URLClassLoader(new java.net.URL[0], null);
        Class<?> stringFromChild = Class.forName("java.lang.String", true, child);
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("Filter should not match class loaded by a different class loader",
                filter.filter(stringFromChild, "toString"));
    }
}
