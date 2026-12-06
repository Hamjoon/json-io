package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // ---------- Helper classes for testing ----------
    public static class PublicClass {
        public void publicInstance() {}
        private void privateInstance() {}
        protected void protectedInstance() {}
        void packageInstance() {}
        public static void publicStatic() {}
        private static void privateStatic() {}
    }

    // Default‑access (non‑public) class
    static class NonPublicClass {
        public void publicMethod() {}
    }

    public static class WithParams {
        public void methodWithParam(String p) {}
    }

    // ---------- Test subject ----------
    private final MethodFilter filter = new DefaultMethodFilter();

    // ---------- Basic functionality tests ----------
    @Test
    public void filter_PublicInstanceMethod_ReturnsFalse() {
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse("Public instance method in a public class should NOT be filtered", result);
    }

    @Test
    public void filter_PublicStaticMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        assertTrue("Static method should be filtered", result);
    }

    @Test
    public void filter_PrivateInstanceMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClass.class, "privateInstance");
        assertTrue("Private instance method should be filtered", result);
    }

    @Test
    public void filter_ProtectedInstanceMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClass.class, "protectedInstance");
        assertTrue("Protected instance method should be filtered", result);
    }

    @Test
    public void filter_PackagePrivateInstanceMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClass.class, "packageInstance");
        assertTrue("Package‑private instance method should be filtered", result);
    }

    @Test
    public void filter_MethodOnNonPublicClass_ReturnsTrue() {
        boolean result = filter.filter(NonPublicClass.class, "publicMethod");
        assertTrue("Method declared in a non‑public class should be filtered", result);
    }

    @Test
    public void filter_NonExistingMethod_ReturnsFalse() {
        boolean result = filter.filter(PublicClass.class, "doesNotExist");
        assertFalse("Non‑existing method name should result in false (not filtered)", result);
    }

    @Test
    public void filter_MethodWithParameters_ReturnsFalse() {
        // The method exists but has a parameter; ReflectionUtils.getMethod only returns
        // zero‑argument methods, so the filter should behave as if the method were not found.
        boolean result = filter.filter(WithParams.class, "methodWithParam");
        assertFalse("Method with parameters should not be found (filter returns false)", result);
    }

    // ---------- Edge‑case / exception handling tests ----------
    @Test(expected = NullPointerException.class)
    public void filter_NullClass_ThrowsNullPointerException() {
        filter.filter(null, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void filter_NullMethodName_ThrowsNullPointerException() {
        filter.filter(PublicClass.class, null);
    }

    // ---------- Additional sanity checks ----------
    @Test
    public void filter_StaticPrivateMethod_ReturnsTrue() {
        boolean result = filter.filter(PublicClass.class, "privateStatic");
        assertTrue("Static private method should be filtered (static takes precedence)", result);
    }

    @Test
    public void filter_StaticPublicMethod_IsStatic() {
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        // Double‑check that the method is indeed static via reflection
        try {
            java.lang.reflect.Method m = java.lang.Class.forName(PublicClass.class.getName())
                    .getDeclaredMethod("publicStatic");
            assertTrue("Method should be static", Modifier.isStatic(m.getModifiers()));
        } catch (Exception e) {
            fail("Reflection failed while verifying static modifier: " + e);
        }
        assertTrue("Static public method should be filtered", result);
    }
}
