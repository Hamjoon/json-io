package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link NamedMethodFilter}.
 */
public class NamedMethodFilterTest {

    /**
     * Verify that a filter created with a specific class and method name matches
     * exactly the same class and method name.
     */
    @Test
    public void filter_MatchesExactly_ReturnsTrue() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertTrue("Exact match should return true", filter.filter(String.class, "length"));
    }

    /**
     * Verify that a filter does not match when the class differs.
     */
    @Test
    public void filter_DifferentClass_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Different class should return false", filter.filter(Integer.class, "length"));
    }

    /**
     * Verify that a filter does not match when the method name differs.
     */
    @Test
    public void filter_DifferentMethodName_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Different method name should return false", filter.filter(String.class, "substring"));
    }

    /**
     * Verify that a null class argument is handled safely and returns false.
     */
    @Test
    public void filter_NullClassArgument_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Null class argument should return false", filter.filter(null, "length"));
    }

    /**
     * Verify that a null method name argument is handled safely and returns false.
     */
    @Test
    public void filter_NullMethodNameArgument_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Null method name argument should return false", filter.filter(String.class, null));
    }

    /**
     * Verify that both arguments being null also results in false.
     */
    @Test
    public void filter_BothArgumentsNull_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Both arguments null should return false", filter.filter(null, null));
    }

    /**
     * Verify that constructing the filter with a {@code null} class leads to a
     * {@link NullPointerException} when a non‑null class is supplied to {@code filter}.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_NullClass_ThrowsWhenFiltering() {
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // The filter method will attempt to call this.clazz.equals(clazz) → NPE
        filter.filter(String.class, "anyMethod");
    }

    /**
     * Verify that constructing the filter with a {@code null} method name leads to a
     * {@link NullPointerException} when a non‑null method name is supplied to {@code filter}.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_NullMethodName_ThrowsWhenFiltering() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // The filter method will attempt to call this.methodName.equals(methodName) → NPE
        filter.filter(String.class, "anyMethod");
    }

    /**
     * Verify that constructing the filter with both fields {@code null} also throws
     * {@link NullPointerException} when any non‑null argument is supplied.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_BothNull_ThrowsWhenFiltering() {
        NamedMethodFilter filter = new NamedMethodFilter(null, null);
        // Any non‑null argument will cause a NPE on the first equals call
        filter.filter(String.class, "anyMethod");
    }

    /**
     * Additional sanity check: when the internal fields are non‑null but the
     * arguments supplied to {@code filter} are {@code null}, the method still
     * returns {@code false} and does NOT throw an exception.
     */
    @Test
    public void filter_NullArguments_DoNotThrow() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // Both variations should return false, not throw
        assertFalse(filter.filter(null, "length"));
        assertFalse(filter.filter(String.class, null));
        assertFalse(filter.filter(null, null));
    }

    /**
     * Verify that the filter uses {@link Object#equals(Object)} semantics.
     * Even though Class objects are unique per loader, we can still check that
     * a different Class object with the same name (loaded by a different
     * classloader) would not be considered equal – this is the natural behavior
     * of {@code Class.equals}. The test ensures we aren't using identity (==)
     * by accident.
     */
    @Test
    public void filter_UsesEquals_NotIdentity() throws Exception {
        // Load String class via a new classloader to obtain a distinct Class object.
        ClassLoader parent = NamedMethodFilterTest.class.getClassLoader();
        java.net.URL[] urls = {};
        java.net.URLClassLoader isolated = new java.net.URLClassLoader(urls, null);
        Class<?> isolatedString = Class.forName("java.lang.String", true, isolated);

        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // The isolated String class is not equal to the standard String.class
        assertFalse("Different Class objects with same name should not match", filter.filter(isolatedString, "length"));
    }
}
