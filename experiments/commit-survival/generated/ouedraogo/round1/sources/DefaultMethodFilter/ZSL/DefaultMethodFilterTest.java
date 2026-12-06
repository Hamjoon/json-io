package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    private final MethodFilter filter = new DefaultMethodFilter();

    // -----------------------------------------------------------------------
    // Helper classes used for the tests
    // -----------------------------------------------------------------------

    /** Public class with a mix of static, public, private and parameterized methods */
    public static class PublicTestClass {
        public static void staticMethod() { }

        public void publicInstanceMethod() { }

        private void privateInstanceMethod() { }

        public void methodWithParam(String s) { }
    }

    /** Package‑private (non‑public) class */
    static class PackagePrivateTestClass {
        public void publicMethod() { }

        private void privateMethod() { }
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    @Test
    public void testStaticMethodIsFiltered() {
        assertTrue("Static methods should be filtered",
                filter.filter(PublicTestClass.class, "staticMethod"));
    }

    @Test
    public void testPublicInstanceMethodIsNotFiltered() {
        assertFalse("Public instance methods on public classes should NOT be filtered",
                filter.filter(PublicTestClass.class, "publicInstanceMethod"));
    }

    @Test
    public void testPrivateInstanceMethodIsFiltered() {
        assertTrue("Non‑public methods should be filtered",
                filter.filter(PublicTestClass.class, "privateInstanceMethod"));
    }

    @Test
    public void testMethodOnNonPublicClassIsFiltered() {
        assertTrue("Methods declared in non‑public classes should be filtered",
                filter.filter(PackagePrivateTestClass.class, "publicMethod"));
    }

    @Test
    public void testMethodNotFoundReturnsFalse() {
        assertFalse("When the method does not exist filter should return false",
                filter.filter(PublicTestClass.class, "nonExistentMethod"));
    }

    @Test
    public void testMethodWithParametersIsIgnoredAndReturnsFalse() {
        // ReflectionUtils.getMethod only finds zero‑argument methods.
        // Therefore a method that requires parameters will result in a null Method,
        // and the filter should return false.
        assertFalse("Methods that require parameters should not be filtered (treated as not found)",
                filter.filter(PublicTestClass.class, "methodWithParam"));
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks on the modifier logic (not required for coverage,
    // but they document the expected behaviour of the Modifier checks)
    // -----------------------------------------------------------------------

    @Test
    public void testModifierChecksDirectly() throws NoSuchMethodException {
        // Verify that the static method is indeed static
        assertTrue(Modifier.isStatic(PublicTestClass.class.getMethod("staticMethod").getModifiers()));

        // Verify that the public instance method is public and non‑static
        assertTrue(Modifier.isPublic(PublicTestClass.class.getMethod("publicInstanceMethod").getModifiers()));
        assertFalse(Modifier.isStatic(PublicTestClass.class.getMethod("publicInstanceMethod").getModifiers()));

        // Verify that the private instance method is not public
        assertFalse(Modifier.isPublic(PublicTestClass.class.getDeclaredMethod("privateInstanceMethod").getModifiers()));
    }
}
