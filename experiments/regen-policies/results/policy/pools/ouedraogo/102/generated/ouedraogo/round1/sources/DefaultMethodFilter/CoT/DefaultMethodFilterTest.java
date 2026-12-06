package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // -----------------------------------------------------------------
    // Helper classes used for the different test scenarios
    // -----------------------------------------------------------------

    /** Public class with various methods */
    public static class PublicClass {
        public void publicInstance() { /* no‑op */ }
        public static void publicStatic() { /* no‑op */ }
        private void privateInstance() { /* no‑op */ }
        protected void protectedInstance() { /* no‑op */ }
        void packagePrivateInstance() { /* no‑op */ }
        public void methodWithParam(String s) { /* no‑op */ }
    }

    /** Package‑private class (non‑public) */
    static class PackagePrivateClass {
        public void publicInstance() { /* no‑op */ }
    }

    // -----------------------------------------------------------------
    // 1️⃣  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testFilterPublicInstanceMethod_ReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse("Public instance method on public class should NOT be filtered", result);
    }

    @Test
    public void testFilterPublicStaticMethod_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        assertTrue("Public static method should be filtered", result);
    }

    @Test
    public void testFilterPrivateMethod_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "privateInstance");
        assertTrue("Private method should be filtered", result);
    }

    @Test
    public void testFilterProtectedMethod_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "protectedInstance");
        assertTrue("Protected method should be filtered", result);
    }

    @Test
    public void testFilterPackagePrivateMethod_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "packagePrivateInstance");
        assertTrue("Package‑private method should be filtered", result);
    }

    @Test
    public void testFilterMethodOnNonPublicClass_ReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PackagePrivateClass.class, "publicInstance");
        assertTrue("Method on a non‑public class should be filtered", result);
    }

    // -----------------------------------------------------------------
    // 2️⃣  Edge‑case tests
    // -----------------------------------------------------------------

    @Test
    public void testFilterMethodNotFound_ReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "nonExistingMethod");
        assertFalse("Non‑existent method should return false (not filtered)", result);
    }

    @Test
    public void testFilterMethodWithParameters_ReturnsFalse() {
        // The method exists but has a parameter, so ReflectionUtils.getMethod will return null.
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "methodWithParam");
        assertFalse("Method with parameters should be ignored and return false", result);
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWithNullClass_ThrowsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(null, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWithNullMethodName_ThrowsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(PublicClass.class, null);
    }

    // -----------------------------------------------------------------
    // 3️⃣  Additional sanity checks using ReflectionUtils directly
    // -----------------------------------------------------------------

    @Test
    public void testReflectionUtilsFindsZeroArgMethod() throws Exception {
        // Verify that the helper ReflectionUtils behaves as the filter expects.
        Method m = ReflectionUtils.getMethod(PublicClass.class, "publicInstance");
        assertNotNull("ReflectionUtils should locate publicInstance", m);
        assertEquals(0, m.getParameterCount());
    }

    @Test
    public void testReflectionUtilsReturnsNullForMethodWithArgs() throws Exception {
        Method m = ReflectionUtils.getMethod(PublicClass.class, "methodWithParam");
        assertNull("ReflectionUtils should return null for methodWithParam because it has parameters", m);
    }
}
