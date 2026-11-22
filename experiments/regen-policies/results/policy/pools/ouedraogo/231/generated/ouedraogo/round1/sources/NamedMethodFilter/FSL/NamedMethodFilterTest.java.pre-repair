package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    // Helper class used for testing class equality
    private static class DummyClass {}

    @Test
    public void filter_ReturnsTrue_WhenClassAndMethodMatchExactly() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertTrue("Exact match should return true", filter.filter(String.class, "trim"));
    }

    @Test
    public void filter_ReturnsFalse_WhenClassDoesNotMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Different class should return false", filter.filter(Integer.class, "trim"));
    }

    @Test
    public void filter_ReturnsFalse_WhenMethodNameDoesNotMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Different method name should return false", filter.filter(String.class, "length"));
    }

    @Test
    public void filter_ReturnsFalse_WhenBothClassAndMethodDoNotMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Both class and method different should return false", filter.filter(Integer.class, "size"));
    }

    @Test
    public void filter_ReturnsFalse_WhenClassArgumentIsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Null class argument should return false", filter.filter(null, "trim"));
    }

    @Test
    public void filter_ReturnsFalse_WhenMethodNameArgumentIsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Null method name argument should return false", filter.filter(String.class, null));
    }

    @Test
    public void filter_ReturnsFalse_WhenBothArgumentsAreNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        assertFalse("Both arguments null should return false", filter.filter(null, null));
    }

    @Test
    public void filter_ThrowsNullPointerException_WhenConstructedWithNullClass() {
        NamedMethodFilter filter = new NamedMethodFilter(null, "someMethod");
        try {
            filter.filter(String.class, "someMethod");
            fail("Expected NullPointerException because stored clazz is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }

    @Test
    public void filter_ThrowsNullPointerException_WhenConstructedWithNullMethodName() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        try {
            filter.filter(String.class, "anyMethod");
            fail("Expected NullPointerException because stored methodName is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }

    @Test
    public void filter_UsesEqualsNotIdentity_ForClassAndMethodName() {
        // Use a distinct Class object that is still equal to String.class (via class loader identity)
        Class<?> stringClass = String.class;
        NamedMethodFilter filter = new NamedMethodFilter(stringClass, new String("trim"));
        assertTrue("Equality should work even when different String instances are used", filter.filter(String.class, "trim"));
    }

    @Test
    public void filter_DistinguishesBetweenSubclasses() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClass.class, "process");
        assertFalse("Subclass should not match superclass filter", filter.filter(SubDummy.class, "process"));
    }

    // Subclass used for the subclass test above
    private static class SubDummy extends DummyClass {}
}
