package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    // ----------------------------------------------------------------------
    // Helper classes used for the various test scenarios
    // ----------------------------------------------------------------------
    /** Public class with a mixture of method visibilities and static/instance. */
    public static class PublicClass {
        public void publicInstance() { }
        public static void publicStatic() { }
        private void privateInstance() { }
        protected void protectedInstance() { }
    }

    /** Package‑private (non‑public) class with a public method. */
    static class PackagePrivateClass {
        public void publicInstance() { }
    }

    // ----------------------------------------------------------------------
    // The filter under test
    // ----------------------------------------------------------------------
    private final MethodFilter filter = new DefaultMethodFilter();

    // ----------------------------------------------------------------------
    // Test cases
    // ----------------------------------------------------------------------

    /** When the method name does not exist the filter should return false. */
    @Test
    public void testMethodNotFound() {
        boolean result = filter.filter(PublicClass.class, "nonExistentMethod");
        assertFalse("filter should return false for a method that does not exist", result);
    }

    /** Static methods are always filtered, regardless of visibility. */
    @Test
    public void testStaticMethodFiltered() {
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        assertTrue("static methods must be filtered (return true)", result);
    }

    /** Methods declared in a non‑public class must be filtered. */
    @Test
    public void testNonPublicClassFiltered() {
        boolean result = filter.filter(PackagePrivateClass.class, "publicInstance");
        assertTrue("methods on non‑public classes must be filtered (return true)", result);
    }

    /** Non‑public (private/protected) methods in a public class must be filtered. */
    @Test
    public void testNonPublicMethodFiltered() throws NoSuchMethodException {
        // Private method
        boolean privateResult = filter.filter(PublicClass.class, "privateInstance");
        assertTrue("private methods must be filtered (return true)", privateResult);

        // Protected method
        boolean protectedResult = filter.filter(PublicClass.class, "protectedInstance");
        assertTrue("protected methods must be filtered (return true)", protectedResult);
    }

    /** A public instance method on a public class should NOT be filtered. */
    @Test
    public void testPublicInstanceMethodNotFiltered() {
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse("public instance methods on public classes should not be filtered (return false)", result);
    }

    /** Verify that the underlying Method object has the expected modifiers. */
    @Test
    public void testMethodModifiersMatchFilterLogic() throws NoSuchMethodException {
        // Verify a public static method is indeed static
        Method staticMethod = PublicClass.class.getDeclaredMethod("publicStatic");
        assertTrue("Method should be static", Modifier.isStatic(staticMethod.getModifiers()));

        // Verify a private method is indeed non‑public
        Method privateMethod = PublicClass.class.getDeclaredMethod("privateInstance");
        assertFalse("Method should not be public", Modifier.isPublic(privateMethod.getModifiers()));
    }
}
