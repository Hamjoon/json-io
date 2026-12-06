package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    private final MethodFilter filter = new DefaultMethodFilter();

    /* --------------------------------------------------------------------- */
    /* Helper test classes with various visibility and method modifiers      */
    /* --------------------------------------------------------------------- */

    // Public class with a public instance method (should NOT be filtered)
    public static class PublicClass {
        public void publicInstanceMethod() { }
        private void privateInstanceMethod() { }
        public static void publicStaticMethod() { }
        public void methodWithParam(String s) { }
    }

    // Package‑private class (non‑public) with a public instance method
    static class PackagePrivateClass {
        public void publicMethodInNonPublicClass() { }
    }

    // Public class with a private instance method (should be filtered)
    public static class PublicClassWithPrivateMethod {
        private void privateMethod() { }
    }

    // Public class with a static method (should be filtered)
    public static class PublicClassWithStaticMethod {
        public static void staticMethod() { }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void filter_NonExistentMethod_ReturnsFalse() {
        boolean result = filter.filter(PublicClass.class, "doesNotExist");
        assertFalse("Non‑existent method should not be filtered (return false)", result);
    }

    @Test
    public void filter_StaticMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClassWithStaticMethod.class, "staticMethod");
        assertTrue("Static methods must be filtered (return true)", result);
    }

    @Test
    public void filter_MethodOnNonPublicClass_ReturnsTrue() {
        boolean result = filter.filter(PackagePrivateClass.class, "publicMethodInNonPublicClass");
        assertTrue("Methods declared in non‑public classes must be filtered (return true)", result);
    }

    @Test
    public void filter_NonPublicMethodInPublicClass_ReturnsTrue() {
        boolean result = filter.filter(PublicClassWithPrivateMethod.class, "privateMethod");
        assertTrue("Non‑public methods in public classes must be filtered (return true)", result);
    }

    @Test
    public void filter_PublicInstanceMethodInPublicClass_ReturnsFalse() {
        boolean result = filter.filter(PublicClass.class, "publicInstanceMethod");
        assertFalse("Public instance methods in public classes should NOT be filtered (return false)", result);
    }

    @Test
    public void filter_MethodWithParameters_ReturnsFalse() {
        // ReflectionUtils.getMethod is expected to return null for methods that have parameters,
        // causing the filter to return false.
        boolean result = filter.filter(PublicClass.class, "methodWithParam");
        assertFalse("Methods with parameters are not considered (ReflectionUtils returns null) and should not be filtered", result);
    }
}
