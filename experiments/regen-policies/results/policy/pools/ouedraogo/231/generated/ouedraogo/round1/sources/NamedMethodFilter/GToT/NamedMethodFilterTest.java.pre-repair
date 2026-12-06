package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /**
     * Helper classes used only for testing class‑equality behaviour.
     */
    private static class BaseClass { }
    private static class SubClass extends BaseClass { }

    /**
     * Verify that the constructor correctly stores the supplied class and method name.
     * The only observable behaviour is through the {@code filter} method, so we
     * assert that a matching call returns {@code true}.
     */
    @Test
    public void testConstructorStoresValues() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertTrue("filter should accept the exact class and method name supplied at construction",
                filter.filter(String.class, "toString"));
    }

    /**
     * The filter should return {@code true} when both the class and method name
     * exactly match those supplied to the constructor.
     */
    @Test
    public void testFilterMatchesExactClassAndMethod() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertTrue(filter.filter(Integer.class, "intValue"));
    }

    /**
     * If the class argument differs, the filter must return {@code false}
     * even when the method name matches.
     */
    @Test
    public void testFilterReturnsFalseWhenClassMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(Long.class, "intValue"));
    }

    /**
     * If the method name argument differs, the filter must return {@code false}
     * even when the class matches.
     */
    @Test
    public void testFilterReturnsFalseWhenMethodNameMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(Integer.class, "longValue"));
    }

    /**
     * Both class and method name mismatching must also yield {@code false}.
     */
    @Test
    public void testFilterReturnsFalseWhenBothMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(Long.class, "longValue"));
    }

    /**
     * The filter must safely handle a {@code null} class argument and return {@code false}.
     */
    @Test
    public void testFilterHandlesNullClass() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(null, "intValue"));
    }

    /**
     * The filter must safely handle a {@code null} method name argument and return {@code false}.
     */
    @Test
    public void testFilterHandlesNullMethodName() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(Integer.class, null));
    }

    /**
     * When both arguments are {@code null} the filter must still return {@code false}.
     */
    @Test
    public void testFilterHandlesBothNull() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse(filter.filter(null, null));
    }

    /**
     * Equality is strict: a subclass does **not** match the stored superclass.
     */
    @Test
    public void testFilterDoesNotMatchSubclass() {
        NamedMethodFilter filter = new NamedMethodFilter(BaseClass.class, "someMethod");
        assertFalse(filter.filter(SubClass.class, "someMethod"));
    }

    /**
     * Verify that the filter is case‑sensitive for method names.
     */
    @Test
    public void testFilterMethodNameCaseSensitivity() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse(filter.filter(String.class, "ToString"));
    }

    /**
     * Verify that the filter works with primitive type classes (e.g., int.class).
     */
    @Test
    public void testFilterWithPrimitiveClass() {
        NamedMethodFilter filter = new NamedMethodFilter(int.class, "intValue");
        // Primitive class does not have a method named "intValue", but the filter only checks equality.
        assertTrue(filter.filter(int.class, "intValue"));
    }
}
