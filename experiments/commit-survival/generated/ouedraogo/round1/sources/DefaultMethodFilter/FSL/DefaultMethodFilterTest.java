package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    private final MethodFilter filter = new DefaultMethodFilter();

    // ---------- Helper classes for testing ----------

    /** Public class with a public instance method (should NOT be filtered). */
    public static class PublicClass {
        public void instanceMethod() {}
        public static void staticMethod() {}
        private void privateMethod() {}
        protected void protectedMethod() {}
    }

    /** Package‑private (non‑public) class with a public instance method (should be filtered). */
    static class PackagePrivateClass {
        public void instanceMethod() {}
    }

    /** Public class with a static method (should be filtered). */
    public static class ClassWithStatic {
        public static void staticMethod() {}
    }

    /** Public class with a private method (should be filtered). */
    public static class ClassWithPrivate {
        private void privateMethod() {}
    }

    /** Public class with a protected method (should be filtered). */
    public static class ClassWithProtected {
        protected void protectedMethod() {}
    }

    // ---------- Test cases ----------

    @Test
    public void testStaticMethodIsFiltered() {
        assertTrue("Static methods must be filtered",
                filter.filter(ClassWithStatic.class, "staticMethod"));
    }

    @Test
    public void testPublicInstanceMethodIsNotFiltered() {
        assertFalse("Public instance methods on public classes must NOT be filtered",
                filter.filter(PublicClass.class, "instanceMethod"));
    }

    @Test
    public void testMethodOnNonPublicClassIsFiltered() {
        assertTrue("Methods declared in non‑public classes must be filtered",
                filter.filter(PackagePrivateClass.class, "instanceMethod"));
    }

    @Test
    public void testPrivateMethodIsFiltered() {
        assertTrue("Non‑public methods must be filtered",
                filter.filter(ClassWithPrivate.class, "privateMethod"));
    }

    @Test
    public void testProtectedMethodIsFiltered() {
        assertTrue("Protected methods must be filtered",
                filter.filter(ClassWithProtected.class, "protectedMethod"));
    }

    @Test
    public void testMethodNotFoundReturnsFalse() {
        assertFalse("When the method cannot be found the filter must return false",
                filter.filter(PublicClass.class, "nonExistentMethod"));
    }

    // Additional sanity checks on the modifiers to ensure our test data is correct
    @Test
    public void verifyTestHelperModifiers() throws NoSuchMethodException {
        // static method
        assertTrue(Modifier.isStatic(PublicClass.class.getMethod("staticMethod").getModifiers()));
        // public instance method
        assertTrue(Modifier.isPublic(PublicClass.class.getMethod("instanceMethod").getModifiers()));
        // private method
        assertTrue(Modifier.isPrivate(ClassWithPrivate.class.getDeclaredMethod("privateMethod").getModifiers()));
        // protected method
        assertTrue(Modifier.isProtected(ClassWithProtected.class.getDeclaredMethod("protectedMethod").getModifiers()));
        // non‑public class
        assertFalse(Modifier.isPublic(PackagePrivateClass.class.getModifiers()));
    }
}
