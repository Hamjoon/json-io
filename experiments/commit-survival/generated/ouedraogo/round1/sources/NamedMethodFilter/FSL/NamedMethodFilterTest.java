package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    // Helper class to have a distinct type for testing
    private static class DummyClass {}

    @Test
    public void filter_MatchingClassAndMethod_ReturnsTrue() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertTrue("Filter should return true when both class and method name match",
                filter.filter(String.class, "toString"));
    }

    @Test
    public void filter_DifferentClass_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should return false when class does not match",
                filter.filter(String.class, "intValue"));
    }

    @Test
    public void filter_DifferentMethodName_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Filter should return false when method name does not match",
                filter.filter(String.class, "charAt"));
    }

    @Test
    public void filter_BothDifferent_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClass.class, "dummyMethod");
        assertFalse("Filter should return false when both class and method name differ",
                filter.filter(String.class, "toString"));
    }

    @Test
    public void filter_EmptyMethodName_MatchesWhenEmpty() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "");
        assertTrue("Filter should match when stored method name is empty and argument is empty",
                filter.filter(String.class, ""));
    }

    @Test
    public void filter_NullClassArgument_ThrowsNullPointerException() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        try {
            filter.filter(null, "toString");
            fail("Expected NullPointerException when clazz argument is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void filter_NullMethodNameArgument_ThrowsNullPointerException() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        try {
            filter.filter(String.class, null);
            fail("Expected NullPointerException when methodName argument is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void constructor_NullStoredClass_FilterThrowsNPE() {
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        try {
            filter.filter(String.class, "anyMethod");
            fail("Expected NullPointerException when stored clazz is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void constructor_NullStoredMethodName_FilterThrowsNPE() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        try {
            filter.filter(String.class, "anyMethod");
            fail("Expected NullPointerException when stored methodName is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void filter_ImplementationOfMethodFilter_InterfaceWorks() {
        // Verify that NamedMethodFilter can be used through the MethodFilter interface
        MethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertTrue(filter.filter(Integer.class, "intValue"));
        assertFalse(filter.filter(Integer.class, "valueOf"));
    }
}
