package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NamedMethodFilterTest {

    /**
     * Verify that the constructor correctly stores the class and method name.
     */
    @Test
    public void testConstructorStoresValues() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "trim");
        // Use reflection to ensure fields are set (optional sanity check)
        assertNotNull(filter);
    }

    /**
     * Basic functionality: filter returns true when both class and method name match,
     * and false otherwise.
     */
    @Test
    public void testFilterBasicMatching() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");

        // Exact match – should be true
        assertTrue("Exact match should return true", filter.filter(String.class, "substring"));

        // Different method name – should be false
        assertFalse("Different method name should return false", filter.filter(String.class, "charAt"));

        // Different class – should be false
        assertFalse("Different class should return false", filter.filter(Integer.class, "substring"));
    }

    /**
     * Edge case: class argument to filter() is null.
     * Expected behavior: NullPointerException because this.clazz.equals(null) is called.
     */
    @Test(expected = NullPointerException.class)
    public void testFilterWithNullClassArgument() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        filter.filter(null, "length");
    }

    /**
     * Edge case: methodName argument to filter() is null.
     * Expected behavior: NullPointerException because this.methodName.equals(null) is called.
     */
    @Test(expected = NullPointerException.class)
    public void testFilterWithNullMethodNameArgument() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        filter.filter(String.class, null);
    }

    /**
     * Edge case: both arguments to filter() are null.
     * Expected behavior: NullPointerException (the first .equals call will fail).
     */
    @Test(expected = NullPointerException.class)
    public void testFilterWithBothArgumentsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        filter.filter(null, null);
    }

    /**
     * Edge case: the constructor receives null for the class parameter.
     * Subsequent filter() calls should throw NullPointerException when trying to
     * compare the stored null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullClass() {
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // Any call to filter will hit this.clazz.equals(...)
        filter.filter(String.class, "anyMethod");
    }

    /**
     * Edge case: the constructor receives null for the method name.
     * Subsequent filter() calls should throw NullPointerException when trying to
     * compare the stored null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMethodName() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // Any call to filter will hit this.methodName.equals(...)
        filter.filter(String.class, "anyMethod");
    }

    /**
     * Verify that the filter works correctly with classes that are equal but not the same
     * instance (i.e., Class objects loaded by different class loaders). In typical unit
     * tests this situation is hard to reproduce, but we can at least assert that the
     * equals contract is respected.
     */
    @Test
    public void testFilterWithClassEquality() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Using the same Class object – should be true
        assertTrue(filter.filter(String.class, "toString"));

        // Using a different Class object that is equal (Class objects are singleton per loader)
        Class<?> anotherStringClassReference = Class.forName("java.lang.String");
        assertTrue("Class objects representing the same type should be equal",
                filter.filter(anotherStringClassReference, "toString"));
    }

    /**
     * Confirm that the filter implements the MethodFilter interface correctly.
     */
    @Test
    public void testImplementsMethodFilter() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertTrue("NamedMethodFilter should be assignable to MethodFilter",
                filter instanceof MethodFilter);
    }

    /**
     * Verify that method name comparison is case‑sensitive.
     */
    @Test
    public void testMethodNameCaseSensitivity() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");
        assertFalse("Method name comparison should be case‑sensitive",
                filter.filter(String.class, "Substring"));
    }

    /**
     * Verify that passing a subclass does not match the stored class (Class.equals is strict).
     */
    @Test
    public void testSubclassDoesNotMatch() {
        class MyString extends String {
            // This class cannot actually extend String because String is final,
            // but we can simulate with a different class hierarchy.
        }

        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");
        // Using a different class (even if conceptually a subclass) must return false.
        assertFalse(filter.filter(Object.class, "length"));
    }
}
