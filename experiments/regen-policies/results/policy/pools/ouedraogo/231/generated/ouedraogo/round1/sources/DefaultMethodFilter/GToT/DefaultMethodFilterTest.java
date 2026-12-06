package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // -----------------------------------------------------------------------
    // Helper classes used in the tests
    // -----------------------------------------------------------------------

    /** Public class with a static method */
    public static class PublicStaticClass {
        public static void staticMethod() { }
        public void instanceMethod() { }
        protected void protectedMethod() { }
        private void privateMethod() { }
    }

    /** Public class with a protected method (non‑public) */
    public static class PublicProtectedClass {
        protected void protectedMethod() { }
    }

    /** Public class with a private method (non‑public) */
    public static class PublicPrivateClass {
        private void privateMethod() { }
    }

    /** Package‑private (non‑public) class with a public method */
    static class PackagePrivateClass {
        public void publicMethod() { }
    }

    /** Public class that does NOT declare the requested method */
    public static class NoSuchMethodClass { }

    // -----------------------------------------------------------------------
    // Basic functionality tests (one per public method of DefaultMethodFilter)
    // -----------------------------------------------------------------------

    @Test
    public void testFilter_staticMethod_isFiltered() {
        MethodFilter filter = new DefaultMethodFilter();
        assertTrue("Static methods should be filtered",
                filter.filter(PublicStaticClass.class, "staticMethod"));
    }

    @Test
    public void testFilter_instancePublicMethod_isNotFiltered() {
        MethodFilter filter = new DefaultMethodFilter();
        assertFalse("Public instance methods should NOT be filtered",
                filter.filter(PublicStaticClass.class, "instanceMethod"));
    }

    @Test
    public void testFilter_protectedMethod_isFiltered() {
        MethodFilter filter = new DefaultMethodFilter();
        assertTrue("Protected (non‑public) methods should be filtered",
                filter.filter(PublicStaticClass.class, "protectedMethod"));
    }

    @Test
    public void testFilter_privateMethod_isFiltered() {
        MethodFilter filter = new DefaultMethodFilter();
        assertTrue("Private (non‑public) methods should be filtered",
                filter.filter(PublicStaticClass.class, "privateMethod"));
    }

    @Test
    public void testFilter_methodOnNonPublicClass_isFiltered() {
        MethodFilter filter = new DefaultMethodFilter();
        assertTrue("Methods declared on a non‑public class should be filtered",
                filter.filter(PackagePrivateClass.class, "publicMethod"));
    }

    @Test
    public void testFilter_nonExistentMethod_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        assertFalse("Non‑existent methods should return false (not filtered)",
                filter.filter(NoSuchMethodClass.class, "doesNotExist"));
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testFilter_nullClass_throwsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(null, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testFilter_nullMethodName_throwsNPE() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(PublicStaticClass.class, null);
    }

    @Test
    public void testFilter_methodWithParameters_isNotConsidered() {
        // The filter logic only cares about methods with zero parameters.
        // We create a class with a zero‑arg method and a one‑arg method.
        class WithParams {
            public void zeroArg() { }
            public void oneArg(String s) { }
        }

        MethodFilter filter = new DefaultMethodFilter();

        // zero‑arg public instance method → not filtered
        assertFalse(filter.filter(WithParams.class, "zeroArg"));

        // one‑arg method is ignored by ReflectionUtils.getMethod (returns null) → false
        assertFalse(filter.filter(WithParams.class, "oneArg"));
    }

    @Test
    public void testFilter_staticMethodOnNonPublicClass_isFiltered() {
        // Even though the class is non‑public, the static flag should still cause a true result.
        class NonPublicStatic {
            static void staticMethod() { }
        }

        MethodFilter filter = new DefaultMethodFilter();
        assertTrue(filter.filter(NonPublicStatic.class, "staticMethod"));
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks (ensuring Modifier checks are correct)
    // -----------------------------------------------------------------------

    @Test
    public void testModifierChecks_matchJavaReflection() throws NoSuchMethodException {
        MethodFilter filter = new DefaultMethodFilter();

        // Verify that a public static method is indeed recognized as static
        assertTrue(Modifier.isStatic(PublicStaticClass.class.getMethod("staticMethod").getModifiers()));
        // Verify that a public instance method is not static
        assertFalse(Modifier.isStatic(PublicStaticClass.class.getMethod("instanceMethod").getModifiers()));
        // Verify that a protected method is not public
        assertEquals(0, PublicStaticClass.class.getMethod("protectedMethod").getModifiers() & Modifier.PUBLIC);
        // Verify that a private method is not public
        assertEquals(0, PublicStaticClass.class.getDeclaredMethod("privateMethod").getModifiers() & Modifier.PUBLIC);
        // Verify that a package‑private class has non‑public modifiers
        assertEquals(0, PackagePrivateClass.class.getModifiers() & Modifier.PUBLIC);
    }
}
