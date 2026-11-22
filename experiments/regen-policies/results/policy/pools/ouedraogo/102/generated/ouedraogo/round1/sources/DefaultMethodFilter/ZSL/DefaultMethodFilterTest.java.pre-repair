package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    private final MethodFilter filter = new DefaultMethodFilter();

    // -----------------------------------------------------------------
    // Helper classes used for the different test scenarios
    // -----------------------------------------------------------------

    /** Public class with a public instance method (should NOT be filtered). */
    public static class PublicClass {
        public void instanceMethod() { }
        public static void staticMethod() { }
        protected void protectedMethod() { }
        private void privateMethod() { }
        public void methodWithParam(String s) { }
    }

    /** Package‑private class (non‑public) with a public instance method (should be filtered). */
    static class PackagePrivateClass {
        public void instanceMethod() { }
    }

    /** Public class with a static method (should be filtered). */
    public static class ClassWithStatic {
        public static void staticMethod() { }
    }

    /** Public class with a non‑public instance method (should be filtered). */
    public static class ClassWithNonPublicInstance {
        protected void protectedMethod() { }
        private void privateMethod() { }
    }

    // -----------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------

    /** Method does not exist → filter returns false. */
    @Test
    public void testMethodNotFound() {
        assertFalse("Non‑existent method should not be filtered", filter.filter(PublicClass.class, "noSuchMethod"));
    }

    /** Method exists but has parameters → getMethod returns null → filter returns false. */
    @Test
    public void testMethodWithParametersIsIgnored() {
        assertFalse("Method with parameters should not be filtered (treated as not found)", filter.filter(PublicClass.class, "methodWithParam"));
    }

    /** Public instance method on a public class → should NOT be filtered. */
    @Test
    public void testPublicInstanceMethodOnPublicClass() {
        assertFalse("Public instance method on public class should not be filtered", filter.filter(PublicClass.class, "instanceMethod"));
    }

    /** Public static method → should be filtered. */
    @Test
    public void testPublicStaticMethod() {
        assertTrue("Public static method should be filtered", filter.filter(PublicClass.class, "staticMethod"));
    }

    /** Method on a non‑public (package‑private) class → should be filtered. */
    @Test
    public void testMethodOnNonPublicClass() {
        assertTrue("Method on non‑public class should be filtered", filter.filter(PackagePrivateClass.class, "instanceMethod"));
    }

    /** Non‑public instance method (protected) on a public class → should be filtered. */
    @Test
    public void testProtectedInstanceMethodOnPublicClass() {
        assertTrue("Protected instance method should be filtered", filter.filter(ClassWithNonPublicInstance.class, "protectedMethod"));
    }

    /** Non‑public instance method (private) on a public class → should be filtered. */
    @Test
    public void testPrivateInstanceMethodOnPublicClass() {
        assertTrue("Private instance method should be filtered", filter.filter(ClassWithNonPublicInstance.class, "privateMethod"));
    }

    /** Static method on a public class (different helper) → should be filtered. */
    @Test
    public void testStaticMethodOnSeparateHelperClass() {
        assertTrue("Static method should be filtered", filter.filter(ClassWithStatic.class, "staticMethod"));
    }

    /** Verify that filter is deterministic for repeated calls. */
    @Test
    public void testRepeatedCallsAreConsistent() {
        for (int i = 0; i < 5; i++) {
            assertFalse("Repeated call should consistently return false for public instance method",
                    filter.filter(PublicClass.class, "instanceMethod"));
            assertTrue("Repeated call should consistently return true for static method",
                    filter.filter(PublicClass.class, "staticMethod"));
        }
    }
}
