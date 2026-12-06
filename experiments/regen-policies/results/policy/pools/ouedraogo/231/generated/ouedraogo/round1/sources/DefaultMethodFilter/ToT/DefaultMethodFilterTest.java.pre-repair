package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    /** The class under test – created once for all test methods. */
    private final MethodFilter filter = new DefaultMethodFilter();

    /* --------------------------------------------------------------------- *
     *  Helper classes used to model the different visibility / static cases. *
     * --------------------------------------------------------------------- */

    /** Public top‑level class with a public instance method. */
    public static class PublicClass {
        public void publicInstance() { }
    }

    /** Public top‑level class with a private instance method. */
    public static class PublicClassWithPrivate {
        @SuppressWarnings("unused")
        private void privateInstance() { }
    }

    /** Public top‑level class with a static method. */
    public static class PublicClassWithStatic {
        public static void staticMethod() { }
    }

    /** Package‑private (default) class with a public instance method. */
    static class PackagePrivateClass {
        public void publicInstance() { }
    }

    /** Public top‑level class with an overloaded method that takes a parameter. */
    public static class PublicClassWithParam {
        public void methodWithParam(String s) { }
    }

    /* --------------------------------------------------------------------- *
     *  Test cases – one for each logical branch of the filter implementation. *
     * --------------------------------------------------------------------- */

    /**
     * Static methods must be filtered out (return true) regardless of visibility.
     */
    @Test
    public void staticMethodIsFiltered() {
        boolean result = filter.filter(PublicClassWithStatic.class, "staticMethod");
        assertTrue("Static method should be filtered", result);
    }

    /**
     * A public instance method declared in a public class must *not* be filtered.
     */
    @Test
    public void publicInstanceMethodIsNotFiltered() {
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse("Public instance method should NOT be filtered", result);
    }

    /**
     * A non‑public (private) method declared in a public class must be filtered.
     */
    @Test
    public void privateMethodIsFiltered() {
        boolean result = filter.filter(PublicClassWithPrivate.class, "privateInstance");
        assertTrue("Private method should be filtered", result);
    }

    /**
     * Any method (even if public) declared in a non‑public class must be filtered.
     */
    @Test
    public void methodInPackagePrivateClassIsFiltered() {
        boolean result = filter.filter(PackagePrivateClass.class, "publicInstance");
        assertTrue("Method in package‑private class should be filtered", result);
    }

    /**
     * When the method name does not exist, the filter must return {@code false}.
     */
    @Test
    public void nonExistentMethodReturnsFalse() {
        boolean result = filter.filter(PublicClass.class, "doesNotExist");
        assertFalse("Non‑existent method should return false", result);
    }

    /**
     * Methods that require parameters are not considered by {@link ReflectionUtils#getMethod}
     * (the comment in the source says they are filtered out before reaching this code).
     * The expected behaviour is that the filter returns {@code false} because the lookup
     * yields {@code null}.
     */
    @Test
    public void methodWithParametersIsIgnored() {
        boolean result = filter.filter(PublicClassWithParam.class, "methodWithParam");
        assertFalse("Method with parameters should be ignored (return false)", result);
    }

    /**
     * Passing a {@code null} {@code Class} argument should result in a {@link NullPointerException}
     * (the underlying {@link ReflectionUtils#getMethod} will dereference the class).
     */
    @Test(expected = NullPointerException.class)
    public void nullClassThrowsNPE() {
        filter.filter(null, "anyMethod");
    }

    /**
     * Passing a {@code null} method name should also result in a {@link NullPointerException}
     * because {@link ReflectionUtils#getMethod} will attempt to look up a method with a null name.
     */
    @Test(expected = NullPointerException.class)
    public void nullMethodNameThrowsNPE() {
        filter.filter(PublicClass.class, null);
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks – verify that the filter logic aligns with the
     *  JDK {@link Modifier} constants used in the implementation.
     * --------------------------------------------------------------------- */

    @Test
    public void modifiersCheckMatchesImplementation() throws Exception {
        // Grab the Method object for a private method and verify the bit‑mask logic.
        java.lang.reflect.Method m = ReflectionUtils.getMethod(PublicClassWithPrivate.class, "privateInstance");
        assertNotNull("ReflectionUtils should locate the private method", m);
        int modifiers = m.getModifiers();

        // The filter returns true when ((modifiers & Modifier.PUBLIC) == 0)
        boolean expected = (modifiers & Modifier.PUBLIC) == 0;
        boolean actual = filter.filter(PublicClassWithPrivate.class, "privateInstance");
        assertEquals("Filter result must match direct modifier check", expected, actual);
    }
}
