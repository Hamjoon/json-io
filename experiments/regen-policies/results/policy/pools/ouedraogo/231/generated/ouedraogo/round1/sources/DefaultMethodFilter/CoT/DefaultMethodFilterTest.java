package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // ----------------------------------------------------------------------
    // Helper classes used by the tests
    // ----------------------------------------------------------------------
    public static class PublicClass {
        public void publicInstance() {}
        public static void publicStatic() {}
        private void privateInstance() {}
        protected void protectedInstance() {}
    }

    // Package‑private (non‑public) class
    static class PackagePrivateClass {
        public void publicMethod() {}
        private void privateMethod() {}
    }

    // ----------------------------------------------------------------------
    // 1.  Verify the public API of DefaultMethodFilter
    // ----------------------------------------------------------------------
    @Test
    public void testPublicMethodSignatureExists() throws NoSuchMethodException {
        // The class must implement MethodFilter and expose the filter method
        MethodFilter filter = new DefaultMethodFilter();
        assertNotNull("filter instance must not be null", filter);
        // Verify the method exists with the correct signature
        assertNotNull("filter method must exist",
                DefaultMethodFilter.class.getMethod("filter", Class.class, String.class));
    }

    // ----------------------------------------------------------------------
    // 2.  Basic behaviour tests
    // ----------------------------------------------------------------------
    @Test
    public void testPublicInstanceMethodReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse("Public instance method on a public class should NOT be filtered (return false)",
                result);
    }

    @Test
    public void testStaticMethodReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        assertTrue("Static method should be filtered (return true)", result);
    }

    @Test
    public void testPrivateMethodReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "privateInstance");
        assertTrue("Private method should be filtered (return true)", result);
    }

    @Test
    public void testProtectedMethodReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "protectedInstance");
        assertTrue("Protected method (non‑public) should be filtered (return true)", result);
    }

    @Test
    public void testMethodOnNonPublicClassReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PackagePrivateClass.class, "publicMethod");
        assertTrue("Any method declared in a non‑public class should be filtered (return true)",
                result);
    }

    @Test
    public void testPrivateMethodOnNonPublicClassReturnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PackagePrivateClass.class, "privateMethod");
        assertTrue("Private method on a non‑public class should be filtered (return true)",
                result);
    }

    @Test
    public void testNonExistentMethodReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        boolean result = filter.filter(PublicClass.class, "doesNotExist");
        assertFalse("Non‑existent method name should result in false (method not found)",
                result);
    }

    // ----------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testNullClassThrowsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(null, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testNullMethodNameThrowsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(PublicClass.class, null);
    }

    // ----------------------------------------------------------------------
    // 4.  Verify that the returned value really matches the Modifier logic
    // ----------------------------------------------------------------------
    @Test
    public void testModifierLogicMatchesDirectCheck() throws NoSuchMethodException {
        MethodFilter filter = new DefaultMethodFilter();

        // Public instance method – should be false
        assertEquals(
                Modifier.isStatic(PublicClass.class.getMethod("publicInstance").getModifiers())
                        || !Modifier.isPublic(PublicClass.class.getMethod("publicInstance")
                        .getDeclaringClass().getModifiers())
                        || ((PublicClass.class.getMethod("publicInstance").getModifiers()
                        & Modifier.PUBLIC) == 0),
                filter.filter(PublicClass.class, "publicInstance"));

        // Static method – should be true
        assertEquals(
                Modifier.isStatic(PublicClass.class.getMethod("publicStatic").getModifiers())
                        || !Modifier.isPublic(PublicClass.class.getMethod("publicStatic")
                        .getDeclaringClass().getModifiers())
                        || ((PublicClass.class.getMethod("publicStatic").getModifiers()
                        & Modifier.PUBLIC) == 0),
                filter.filter(PublicClass.class, "publicStatic"));

        // Private method – should be true
        assertEquals(
                Modifier.isStatic(PublicClass.class.getDeclaredMethod("privateInstance")
                        .getModifiers())
                        || !Modifier.isPublic(PublicClass.class.getDeclaredMethod("privateInstance")
                        .getDeclaringClass().getModifiers())
                        || ((PublicClass.class.getDeclaredMethod("privateInstance")
                        .getModifiers() & Modifier.PUBLIC) == 0),
                filter.filter(PublicClass.class, "privateInstance"));
    }
}
