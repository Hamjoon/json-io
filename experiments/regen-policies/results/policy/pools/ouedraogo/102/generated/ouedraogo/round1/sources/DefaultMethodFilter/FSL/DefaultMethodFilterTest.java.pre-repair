package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // -----------------------------------------------------------------
    // Helper classes used to exercise the filter logic
    // -----------------------------------------------------------------
    /** Public class with a mixture of method visibilities */
    public static class PublicClass {
        public void publicInstance() { }
        public static void publicStatic() { }
        protected void protectedInstance() { }
        private void privateInstance() { }
    }

    /** Package‑private (non‑public) class */
    static class PackagePrivateClass {
        public void publicInstance() { }
        static void staticInstance() { }
    }

    // -----------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------

    @Test
    public void testFilterStaticMethod() {
        MethodFilter filter = new DefaultMethodFilter();
        // static method on a public class → should be filtered (true)
        assertTrue("Static public method must be filtered",
                filter.filter(PublicClass.class, "publicStatic"));
    }

    @Test
    public void testFilterPublicInstanceMethod() {
        MethodFilter filter = new DefaultMethodFilter();
        // public, non‑static method on a public class → should NOT be filtered (false)
        assertFalse("Public instance method must NOT be filtered",
                filter.filter(PublicClass.class, "publicInstance"));
    }

    @Test
    public void testFilterProtectedMethod() {
        MethodFilter filter = new DefaultMethodFilter();
        // protected (non‑public) method on a public class → should be filtered (true)
        assertTrue("Protected method must be filtered",
                filter.filter(PublicClass.class, "protectedInstance"));
    }

    @Test
    public void testFilterPrivateMethod() {
        MethodFilter filter = new DefaultMethodFilter();
        // private (non‑public) method on a public class → should be filtered (true)
        assertTrue("Private method must be filtered",
                filter.filter(PublicClass.class, "privateInstance"));
    }

    @Test
    public void testFilterMethodOnPackagePrivateClass() {
        MethodFilter filter = new DefaultMethodFilter();
        // any method on a non‑public class must be filtered, regardless of its own visibility
        assertTrue("Method on package‑private class must be filtered",
                filter.filter(PackagePrivateClass.class, "publicInstance"));
        assertTrue("Static method on package‑private class must be filtered",
                filter.filter(PackagePrivateClass.class, "staticInstance"));
    }

    @Test
    public void testFilterNonExistingMethod() {
        MethodFilter filter = new DefaultMethodFilter();
        // The method name does not exist → filter should return false
        assertFalse("Non‑existing method must return false",
                filter.filter(PublicClass.class, "doesNotExist"));
    }

    @Test
    public void testFilterNullClassThrowsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        try {
            filter.filter(null, "any");
            fail("Calling filter with null class should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testFilterNullMethodNameReturnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // ReflectionUtils.getMethod will return null for a null method name → filter returns false
        assertFalse("Null method name should result in false",
                filter.filter(PublicClass.class, null));
    }
}
