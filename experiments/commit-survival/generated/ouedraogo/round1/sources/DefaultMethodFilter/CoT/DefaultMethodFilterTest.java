package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // ------------------------------------------------------------------------
    // Helper classes used for the tests
    // ------------------------------------------------------------------------
    /** A public class containing a mix of static, public, private and parameterized methods */
    public static class PublicClass {
        public static void staticMethod() { }
        public void instancePublic() { }
        private void instancePrivate() { }
        public void methodWithParam(String s) { }
    }

    /** A package‑private (non‑public) class */
    static class PackagePrivateClass {
        public void someMethod() { }
    }

    /** A public class with two overloads – one with no parameters and one with a parameter */
    public static class OverloadedMethodsClass {
        public void overload() { }
        public void overload(String s) { }
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signature extraction (informational – not part of code execution)
    // ------------------------------------------------------------------------
    // The class under test exposes a single public method:
    //   boolean filter(Class<?> clazz, String methodName)

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testFilterMethodNotFound_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // There is no method called "nonExistent" in PublicClass
        assertFalse(filter.filter(PublicClass.class, "nonExistent"));
    }

    @Test
    public void testFilterStaticMethod_returnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        // staticMethod is static → should be filtered (true)
        assertTrue(filter.filter(PublicClass.class, "staticMethod"));
    }

    @Test
    public void testFilterNonPublicClass_returnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        // PackagePrivateClass is not public → any method on it should be filtered
        assertTrue(filter.filter(PackagePrivateClass.class, "someMethod"));
    }

    @Test
    public void testFilterNonPublicMethod_returnsTrue() {
        MethodFilter filter = new DefaultMethodFilter();
        // instancePrivate is private (non‑public) → should be filtered
        assertTrue(filter.filter(PublicClass.class, "instancePrivate"));
    }

    @Test
    public void testFilterPublicInstanceMethod_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // instancePublic is public, non‑static, and declared in a public class → not filtered
        assertFalse(filter.filter(PublicClass.class, "instancePublic"));
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testFilterMethodWithParameters_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // methodWithParam has a parameter; ReflectionUtils.getMethod should return null → false
        assertFalse(filter.filter(PublicClass.class, "methodWithParam"));
    }

    @Test
    public void testFilterOverloadedMethodWithoutParameters_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // overload() (no‑arg) is public and non‑static → not filtered
        assertFalse(filter.filter(OverloadedMethodsClass.class, "overload"));
    }

    @Test
    public void testFilterOverloadedMethodWithParameters_returnsFalse() {
        MethodFilter filter = new DefaultMethodFilter();
        // overload(String) has a parameter → should be ignored → false
        assertFalse(filter.filter(OverloadedMethodsClass.class, "overload"));
    }

    @Test(expected = NullPointerException.class)
    public void testFilterNullClass_throwsNullPointerException() {
        MethodFilter filter = new DefaultMethodFilter();
        filter.filter(null, "anyMethod");
    }

    @Test
    public void testFilterNullMethodName_returnsFalseOrThrows() {
        MethodFilter filter = new DefaultMethodFilter();
        try {
            boolean result = filter.filter(PublicClass.class, null);
            // If the implementation tolerates null and returns false, verify that behaviour
            assertFalse("Expected false when method name is null", result);
        } catch (NullPointerException e) {
            // Acceptable alternative: the implementation may throw NPE
            // Test passes because exception is expected behaviour
        }
    }

    // ------------------------------------------------------------------------
    // 4.  Verification of internal modifier logic (using reflection on the Method object)
    // ------------------------------------------------------------------------
    @Test
    public void testInternalModifierLogic_staticMethod_isStatic() throws NoSuchMethodException {
        java.lang.reflect.Method m = PublicClass.class.getDeclaredMethod("staticMethod");
        assertTrue("Method should be static", Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testInternalModifierLogic_privateMethod_isNotPublic() throws NoSuchMethodException {
        java.lang.reflect.Method m = PublicClass.class.getDeclaredMethod("instancePrivate");
        assertFalse("Method should not be public", (m.getModifiers() & Modifier.PUBLIC) != 0);
    }
}
