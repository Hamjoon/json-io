package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilterTest {

    /*--------------------------------------------------------------------
     *  Test fixture classes – each contains a variety of methods with
     *  different visibility and modifiers.  They are deliberately simple
     *  and use only the Java language constructs allowed by the task.
     *-------------------------------------------------------------------*/

    /** Public class – the “normal” case. */
    public static class PublicClass {
        public void publicInstanceMethod() {}
        public static void publicStaticMethod() {}
        protected void protectedInstanceMethod() {}
        void packagePrivateMethod() {}
        private void privateInstanceMethod() {}
        public void methodWithParams(String s) {}   // has a parameter
    }

    /** Package‑private (non‑public) class. */
    static class PackagePrivateClass {
        public void publicMethodInPackagePrivateClass() {}
    }

    /*--------------------------------------------------------------------
     *  System under test – a single instance of the filter implementation.
     *-------------------------------------------------------------------*/
    private final MethodFilter filter = new DefaultMethodFilter();

    /*--------------------------------------------------------------------
     *  1.  Typical positive case – a public, non‑static instance method
     *      declared in a public class should **not** be filtered.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsFalse_forPublicInstanceMethodInPublicClass() {
        assertFalse(filter.filter(PublicClass.class, "publicInstanceMethod"));
    }

    /*--------------------------------------------------------------------
     *  2.  Static methods are always filtered, regardless of visibility.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsTrue_forStaticMethod() {
        assertTrue(filter.filter(PublicClass.class, "publicStaticMethod"));
    }

    /*--------------------------------------------------------------------
     *  3.  Non‑public methods (protected, package‑private, private) in a
     *      public class must be filtered.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsTrue_forNonPublicMethodsInPublicClass() {
        assertTrue(filter.filter(PublicClass.class, "protectedInstanceMethod"));
        assertTrue(filter.filter(PublicClass.class, "packagePrivateMethod"));
        assertTrue(filter.filter(PublicClass.class, "privateInstanceMethod"));
    }

    /*--------------------------------------------------------------------
     *  4.  Any method declared on a non‑public class is filtered, even if the
     *      method itself is public.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsTrue_forMethodInNonPublicClass() {
        assertTrue(filter.filter(PackagePrivateClass.class,
                                 "publicMethodInPackagePrivateClass"));
    }

    /*--------------------------------------------------------------------
     *  5.  When the requested method name does not exist, the filter must
     *      return false (the underlying `ReflectionUtils.getMethod` returns null).
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsFalse_whenMethodDoesNotExist() {
        assertFalse(filter.filter(PublicClass.class, "nonExistentMethod"));
    }

    /*--------------------------------------------------------------------
     *  6.  The filter only works with **zero‑argument** methods.  A method that
     *      has parameters is ignored by `ReflectionUtils.getMethod`, causing a
     *      null result and therefore a false return value.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsFalse_forMethodWithParameters() {
        assertFalse(filter.filter(PublicClass.class, "methodWithParams"));
    }

    /*--------------------------------------------------------------------
     *  7.  Passing a null `Class` reference should cause a `NullPointerException`
     *      (the implementation calls `ReflectionUtils.getMethod` which expects a
     *      non‑null class).  This tests the error‑scenario handling.
     *-------------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void filter_throwsNPE_whenClassIsNull() {
        filter.filter(null, "anyMethod");
    }

    /*--------------------------------------------------------------------
     *  8.  Passing a null method name results in `ReflectionUtils.getMethod`
     *      returning null, and the filter consequently returns false.
     *-------------------------------------------------------------------*/
    @Test
    public void filter_returnsFalse_whenMethodNameIsNull() {
        assertFalse(filter.filter(PublicClass.class, null));
    }
}
