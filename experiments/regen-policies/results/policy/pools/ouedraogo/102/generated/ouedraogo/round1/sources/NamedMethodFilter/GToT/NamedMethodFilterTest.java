package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    // ----------------------------------------------------------------------
    //  Public method extraction
    // ----------------------------------------------------------------------
    // The class under test defines one public method:
    //   boolean filter(Class<?> clazz, String methodName)
    // plus a public constructor:
    //   NamedMethodFilter(Class<?> clazz, String methodName)

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testFilterMatchesExactClassAndMethod() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");
        assertTrue("Filter should return true for matching class and method name",
                filter.filter(String.class, "substring"));
    }

    @Test
    public void testFilterDifferentClassSameMethod() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertFalse("Filter should return false when class does not match even if method name does",
                filter.filter(Long.class, "intValue"));
    }

    @Test
    public void testFilterSameClassDifferentMethod() {
        NamedMethodFilter filter = new NamedMethodFilter(Double.class, "isNaN");
        assertFalse("Filter should return false when method name does not match even if class does",
                filter.filter(Double.class, "toString"));
    }

    @Test
    public void testFilterBothDifferent() {
        NamedMethodFilter filter = new NamedMethodFilter(Boolean.class, "booleanValue");
        assertFalse("Filter should return false when both class and method name differ",
                filter.filter(Character.class, "charValue"));
    }

    // ----------------------------------------------------------------------
    //  Edge‑case tests (null arguments)
    // ----------------------------------------------------------------------
    @Test
    public void testFilterWithNullClassArgument() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // Class.equals(null) returns false, so the whole expression should be false
        assertFalse("Filter should return false when the supplied class argument is null",
                filter.filter(null, "length"));
    }

    @Test
    public void testFilterWithNullMethodNameArgument() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // String.equals(null) returns false, so the whole expression should be false
        assertFalse("Filter should return false when the supplied method name argument is null",
                filter.filter(String.class, null));
    }

    @Test
    public void testFilterWithBothArgumentsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        assertFalse("Filter should return false when both arguments are null",
                filter.filter(null, null));
    }

    // ----------------------------------------------------------------------
    //  Edge‑case tests (null values supplied to the constructor)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterWhenStoredClassIsNull() {
        // Construct with a null class; the filter method will call this.clazz.equals(...)
        // which should throw NullPointerException
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        filter.filter(String.class, "anyMethod"); // triggers NPE
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWhenStoredMethodNameIsNull() {
        // Construct with a null method name; the filter method will call this.methodName.equals(...)
        // which should throw NullPointerException
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        filter.filter(String.class, "anyMethod"); // triggers NPE
    }

    // ----------------------------------------------------------------------
    //  Additional sanity checks
    // ----------------------------------------------------------------------
    @Test
    public void testFilterIsCaseSensitive() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");
        assertFalse("Filter should be case‑sensitive; different case must not match",
                filter.filter(String.class, "SubString"));
    }

    @Test
    public void testFilterWithSubclassDoesNotMatchSuperclass() {
        NamedMethodFilter filter = new NamedMethodFilter(Number.class, "intValue");
        // Integer is a subclass of Number, but the filter checks for exact class equality
        assertFalse("Filter should require exact class match, not assignability",
                filter.filter(Integer.class, "intValue"));
    }
}
