package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /**
     * Verify that the filter returns {@code true} when both the class and method name
     * exactly match the values supplied to the constructor.
     */
    @Test
    public void testFilterMatchesExact() {
        Class<?> targetClass = String.class;
        String targetMethod = "toString";

        NamedMethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);
        assertTrue("Filter should return true for matching class and method name",
                filter.filter(targetClass, targetMethod));
    }

    /**
     * Verify that the filter returns {@code false} when the class does not match,
     * even if the method name does.
     */
    @Test
    public void testFilterClassMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Filter should return false when class does not match",
                filter.filter(Integer.class, "length"));
    }

    /**
     * Verify that the filter returns {@code false} when the method name does not match,
     * even if the class does.
     */
    @Test
    public void testFilterMethodNameMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");
        assertFalse("Filter should return false when method name does not match",
                filter.filter(String.class, "charAt"));
    }

    /**
     * Verify that the filter returns {@code false} when both class and method name differ.
     */
    @Test
    public void testFilterBothMismatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "compareTo");
        assertFalse("Filter should return false when both class and method name differ",
                filter.filter(Integer.class, "intValue"));
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when the caller passes a null
     * class argument to {@code filter}. The implementation calls {@code this.clazz.equals(clazz)},
     * which dereferences {@code clazz} if it is null.
     */
    @Test
    public void testFilterNullClassArgumentThrowsNPE() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "hashCode");
        try {
            filter.filter(null, "hashCode");
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when the caller passes a null
     * method name argument to {@code filter}. The implementation calls
     * {@code this.methodName.equals(methodName)}.
     */
    @Test
    public void testFilterNullMethodNameArgumentThrowsNPE() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "hashCode");
        try {
            filter.filter(String.class, null);
            fail("Expected NullPointerException when methodName argument is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /**
     * Verify that constructing the filter with {@code null} values leads to a
     * {@link NullPointerException} when {@code filter} is invoked, because the
     * internal fields are dereferenced.
     */
    @Test
    public void testConstructorWithNullValuesThrowsNPEOnFilter() {
        NamedMethodFilter filter = new NamedMethodFilter(null, null);
        try {
            filter.filter(String.class, "toString");
            fail("Expected NullPointerException when internal clazz is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Second scenario: only method name is null
        NamedMethodFilter filter2 = new NamedMethodFilter(String.class, null);
        try {
            filter2.filter(String.class, "toString");
            fail("Expected NullPointerException when internal methodName is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /**
     * Verify that empty strings are handled correctly – they are just regular strings.
     */
    @Test
    public void testFilterWithEmptyMethodName() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "");
        assertTrue("Filter should match when empty method name is provided and matches",
                filter.filter(String.class, ""));
        assertFalse("Filter should not match when empty method name does not match",
                filter.filter(String.class, "nonEmpty"));
    }
}
