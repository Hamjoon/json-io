package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // ------------------------------------------------------------------------
    // Helper classes used for the various test scenarios
    // ------------------------------------------------------------------------

    /** Public class with a static method, a public instance method and a private instance method */
    public static class PublicClass {
        public static void staticMethod() { }
        public void publicInstanceMethod() { }
        private void privateInstanceMethod() { }
        public void methodWithParam(String s) { }
    }

    /** Package‑private (non‑public) class with a public instance method */
    static class PackagePrivateClass {
        public void publicMethod() { }
    }

    /** Public class with only a method that has parameters (no zero‑arg method) */
    public static class PublicClassWithParamsOnly {
        public void methodWithOneParam(int i) { }
    }

    // ------------------------------------------------------------------------
    // 1️⃣  Basic functionality tests – one test per logical branch of `filter`
    // ------------------------------------------------------------------------

    /**
     * When the method does not exist at all, {@code filter} must return {@code false}.
     */
    @Test
    public void testFilter_NonExistingMethod_ReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "nonExistingMethod");
        assertFalse("filter should return false for a method that does not exist", result);
    }

    /**
     * Static methods are always accepted (the first condition in the return expression).
     */
    @Test
    public void testFilter_StaticMethod_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "staticMethod");
        assertTrue("filter should return true for static methods", result);
    }

    /**
     * A public instance method declared in a public class and that is itself public
     * should be rejected (all three conditions are false).
     */
    @Test
    public void testFilter_PublicInstanceMethodInPublicClass_ReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "publicInstanceMethod");
        assertFalse("filter should return false for a public instance method in a public class", result);
    }

    /**
     * A public instance method declared in a non‑public (package‑private) class
     * should be accepted because the declaring class is not public.
     */
    @Test
    public void testFilter_MethodInNonPublicClass_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PackagePrivateClass.class, "publicMethod");
        assertTrue("filter should return true for methods in non‑public classes", result);
    }

    /**
     * A non‑public (private) instance method in a public class should be accepted
     * because the method itself is not public.
     */
    @Test
    public void testFilter_NonPublicMethodInPublicClass_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "privateInstanceMethod");
        assertTrue("filter should return true for non‑public methods in a public class", result);
    }

    // ------------------------------------------------------------------------
    // 2️⃣  Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    /**
     * The filter should return {@code false} when the requested method exists
     * but has parameters (the utility only returns zero‑argument methods).
     */
    @Test
    public void testFilter_MethodWithParameters_IsIgnored_ReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "methodWithParam");
        assertFalse("filter should return false for methods that have parameters (treated as non‑existent)", result);
    }

    /**
     * If the supplied {@code clazz} argument is {@code null}, a {@code NullPointerException}
     * is expected because {@code ReflectionUtils.getMethod} will attempt to dereference it.
     */
    @Test(expected = NullPointerException.class)
    public void testFilter_NullClass_ThrowsNullPointerException() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(null, "anyMethod");
    }

    /**
     * If the supplied {@code methodName} argument is {@code null}, a {@code NullPointerException}
     * is expected (the underlying reflection call cannot handle a null name).
     */
    @Test(expected = NullPointerException.class)
    public void testFilter_NullMethodName_ThrowsNullPointerException() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(PublicClass.class, null);
    }

    /**
     * Verify that the filter correctly interprets a static method that is also private.
     * The static‑check short‑circuits the other conditions, so the result must be {@code true}
     * regardless of the method’s visibility.
     */
    @Test
    public void testFilter_StaticPrivateMethod_ReturnsTrue() {
        // Define a helper class with a static private method
        class Helper {
            @SuppressWarnings("unused")
            private static void hiddenStatic() { }
        }

        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(Helper.class, "hiddenStatic");
        assertTrue("filter should return true for static methods even if they are private", result);
    }

    // ------------------------------------------------------------------------
    // 3️⃣  Additional sanity checks (reflection of modifiers)
    // ------------------------------------------------------------------------

    /**
     * Sanity check that the modifiers used inside the filter correspond to the
     * expected Java reflection values. This does not test the filter directly
     * but documents the assumptions made in the implementation.
     */
    @Test
    public void testModifiers_ExpectationCheck() {
        int staticMod = Modifier.STATIC;
        int publicMod = Modifier.PUBLIC;

        // Verify that the bit‑mask checks used in DefaultMethodFilter work as intended
        assertTrue("STATIC flag should be present in a static method's modifiers",
                (PublicClass.class.getDeclaredMethods()[0].getModifiers() & staticMod) != 0
                        || (PublicClass.class.getDeclaredMethods()[1].getModifiers() & staticMod) != 0);
        assertEquals("PUBLIC modifier constant should equal Modifier.PUBLIC",
                publicMod, Modifier.PUBLIC);
    }
}
