package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    // ----- Typical use cases -------------------------------------------------

    @Test
    public void filterMatchesExactClassAndMethodName_ReturnsTrue() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertTrue("Filter should match when both class and method name are identical",
                filter.filter(String.class, "toString"));
    }

    @Test
    public void filterMismatchedClass_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should not match when class differs",
                filter.filter(Long.class, "intValue"));
    }

    @Test
    public void filterMismatchedMethodName_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(Double.class, "doubleValue");
        assertFalse("Filter should not match when method name differs",
                filter.filter(Double.class, "hashCode"));
    }

    @Test
    public void filterMismatchedBoth_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(Boolean.class, "booleanValue");
        assertFalse("Filter should not match when both class and method name differ",
                filter.filter(Byte.class, "byteValue"));
    }

    // ----- Edge cases ---------------------------------------------------------

    @Test
    public void filterWithSameClassDifferentMethodNameCaseSensitive_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, "toString");
        // method name differs only by case
        assertFalse("Method name comparison should be case‑sensitive",
                filter.filter(Object.class, "ToString"));
    }

    @Test
    public void filterWithNewStringInstanceForMethodName_ReturnsTrue() {
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, new String("equals"));
        // new String instance with same content
        assertTrue("String equality should be based on content, not reference",
                filter.filter(Object.class, new String("equals")));
    }

    @Test
    public void filterWhenFilterCreatedWithSubclassClass_ReturnsTrueOnlyForExactClass() {
        class SuperClass {}
        class SubClass extends SuperClass {}

        NamedMethodFilter filter = new NamedMethodFilter(SuperClass.class, "foo");
        assertTrue("Exact class match should succeed", filter.filter(SuperClass.class, "foo"));
        assertFalse("Subclass should not be considered equal to superclass", filter.filter(SubClass.class, "foo"));
    }

    // ----- Null handling -------------------------------------------------------

    @Test
    public void filterWhenCreatedWithNullClass_ThrowsNullPointerExceptionOnFilter() {
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        try {
            filter.filter(Object.class, "anyMethod");
            fail("Expected NullPointerException because stored class is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void filterWhenCreatedWithNullMethodName_ThrowsNullPointerExceptionOnFilter() {
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, null);
        try {
            filter.filter(Object.class, "anyMethod");
            fail("Expected NullPointerException because stored method name is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void filterWithNullArguments_ReturnsFalseWhenStoredValuesAreNonNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // Both arguments null – should safely return false (no NPE)
        assertFalse("Filter should return false when both arguments are null",
                filter.filter(null, null));
        // Only class null
        assertFalse("Filter should return false when class argument is null",
                filter.filter(null, "length"));
        // Only method name null
        assertFalse("Filter should return false when method name argument is null",
                filter.filter(String.class, null));
    }

    // ----- Consistency checks --------------------------------------------------

    @Test
    public void filterIsReflexiveForSameInstance() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertTrue(filter.filter(Integer.class, "intValue"));
        // calling filter multiple times should give the same result
        assertTrue(filter.filter(Integer.class, "intValue"));
    }

    @Test
    public void filterDoesNotDependOnExternalState() {
        NamedMethodFilter filter = new NamedMethodFilter(java.util.List.class, "size");
        // Changing the class loader or creating new Class objects for the same type does not affect equality
        Class<?> listClass = java.util.ArrayList.class.getSuperclass(); // returns List.class
        assertTrue(filter.filter(listClass, "size"));
    }
}
