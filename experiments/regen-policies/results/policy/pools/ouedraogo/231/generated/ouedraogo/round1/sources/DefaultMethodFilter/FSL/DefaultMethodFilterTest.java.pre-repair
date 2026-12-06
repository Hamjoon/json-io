package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    private final MethodFilter filter = new DefaultMethodFilter();

    // -----------------------------------------------------------------
    // Helper classes with different visibility and method modifiers
    // -----------------------------------------------------------------

    /** Public class with a static method and a public instance method */
    public static class PublicClass {
        public static void staticMethod() { }
        public void publicInstanceMethod() { }
        protected void protectedInstanceMethod() { }
        void packagePrivateInstanceMethod() { }
        private void privateInstanceMethod() { }
    }

    /** Package‑private (default) class with public and static methods */
    static class PackagePrivateClass {
        public void publicMethod() { }
        static void staticMethod() { }
    }

    // -----------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------

    @Test
    public void testStaticMethodIsFiltered() {
        // Static method on a public class – should be filtered (true)
        assertTrue(filter.filter(PublicClass.class, "staticMethod"));
    }

    @Test
    public void testPublicInstanceMethodIsNotFiltered() {
        // Public instance method on a public class – should NOT be filtered (false)
        assertFalse(filter.filter(PublicClass.class, "publicInstanceMethod"));
    }

    @Test
    public void testProtectedInstanceMethodIsFiltered() {
        // Protected method – not public → filtered (true)
        assertTrue(filter.filter(PublicClass.class, "protectedInstanceMethod"));
    }

    @Test
    public void testPackagePrivateInstanceMethodIsFiltered() {
        // Package‑private method – not public → filtered (true)
        assertTrue(filter.filter(PublicClass.class, "packagePrivateInstanceMethod"));
    }

    @Test
    public void testPrivateInstanceMethodIsFiltered() {
        // Private method – not public → filtered (true)
        assertTrue(filter.filter(PublicClass.class, "privateInstanceMethod"));
    }

    @Test
    public void testMethodOnPackagePrivateClassIsFiltered() {
        // Any method on a non‑public class should be filtered, even if the method itself is public
        assertTrue(filter.filter(PackagePrivateClass.class, "publicMethod"));
        // Also static method on a non‑public class
        assertTrue(filter.filter(PackagePrivateClass.class, "staticMethod"));
    }

    @Test
    public void testNonExistingMethodReturnsFalse() {
        // The filter uses ReflectionUtils.getMethod; if the method cannot be found it returns false
        assertFalse(filter.filter(PublicClass.class, "nonExistingMethod"));
        // Also verify a null class argument (ReflectionUtils will return null → false)
        assertFalse(filter.filter(null, "anyMethod"));
    }
}
