package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /** Simple class used only for type comparison in the tests. */
    private static class Dummy {}

    /** Another class to verify that different Class objects are not considered equal. */
    private static class OtherDummy {}

    /**
     * Typical use‑case: the filter is constructed with a specific {@code Class}
     * and method name and should accept exactly that pair.
     */
    @Test
    public void filter_ShouldReturnTrue_WhenClassAndMethodMatch() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertTrue("Expected filter to accept matching class and method name",
                filter.filter(Dummy.class, "doSomething"));
    }

    /**
     * Edge case: same method name but a different {@code Class} should be rejected.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenClassDoesNotMatch() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to reject different class even if method name matches",
                filter.filter(OtherDummy.class, "doSomething"));
    }

    /**
     * Edge case: same {@code Class} but a different method name should be rejected.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenMethodNameDoesNotMatch() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to reject same class with a different method name",
                filter.filter(Dummy.class, "doSomethingElse"));
    }

    /**
     * Error scenario: a {@code null} class argument must be handled safely and return {@code false}.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenClassIsNull() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to return false when the provided class is null",
                filter.filter(null, "doSomething"));
    }

    /**
     * Error scenario: a {@code null} method name argument must be handled safely and return {@code false}.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenMethodNameIsNull() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to return false when the provided method name is null",
                filter.filter(Dummy.class, null));
    }

    /**
     * Error scenario: both arguments {@code null} must be handled safely and return {@code false}.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenBothArgumentsAreNull() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to return false when both arguments are null",
                filter.filter(null, null));
    }

    /**
     * Verify that the filter is case‑sensitive for the method name.
     */
    @Test
    public void filter_ShouldReturnFalse_WhenMethodNameDiffersOnlyByCase() {
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to be case‑sensitive and reject method name with different case",
                filter.filter(Dummy.class, "DoSomething"));
    }

    /**
     * Verify that the filter is case‑sensitive for the class (different class loaders would
     * produce distinct {@code Class} objects; using a different class here demonstrates that
     * equality is based on the exact {@code Class} instance).
     */
    @Test
    public void filter_ShouldReturnFalse_WhenClassDiffersOnlyByNameCase() {
        // Create an anonymous subclass whose name differs only by case.
        class dummy {} // lower‑case name
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "doSomething");
        assertFalse("Expected filter to reject a class with a different name even if case differs only",
                filter.filter(dummy.class, "doSomething"));
    }
}
