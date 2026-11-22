package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedMethodFilterTest {

    // -----------------------------------------------------------------
    // Public methods of NamedMethodFilter (extracted)
    // -----------------------------------------------------------------
    // 1. NamedMethodFilter(Class<?> clazz, String methodName)
    // 2. boolean filter(Class<?> clazz, String methodName)

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testFilterReturnsTrueWhenExactMatch() {
        Class<?> targetClass = String.class;
        String targetMethod = "toString";

        NamedMethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        assertTrue("filter should return true for exact class and method name match",
                filter.filter(targetClass, targetMethod));
    }

    @Test
    public void testFilterReturnsFalseWhenClassDiffers() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Different class, same method name
        assertFalse("filter should return false when class differs",
                filter.filter(Integer.class, "toString"));
    }

    @Test
    public void testFilterReturnsFalseWhenMethodNameDiffers() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Same class, different method name
        assertFalse("filter should return false when method name differs",
                filter.filter(String.class, "hashCode"));
    }

    // -----------------------------------------------------------------
    // Edge‑case tests (null arguments to filter)
    // -----------------------------------------------------------------

    @Test
    public void testFilterHandlesNullClassParameter() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Passing null as the class to be compared – should simply return false,
        // because String.class.equals(null) evaluates to false.
        assertFalse("filter should return false when the class argument is null",
                filter.filter(null, "toString"));
    }

    @Test
    public void testFilterHandlesNullMethodNameParameter() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Passing null as the method name – should return false,
        // because "toString".equals(null) evaluates to false.
        assertFalse("filter should return false when the methodName argument is null",
                filter.filter(String.class, null));
    }

    @Test
    public void testFilterHandlesBothParametersNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");

        // Both arguments null – both equals checks evaluate to false, overall false.
        assertFalse("filter should return false when both arguments are null",
                filter.filter(null, null));
    }

    // -----------------------------------------------------------------
    // Constructor edge‑cases (null values stored in the filter)
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullClassThrowsWhenFiltering() {
        // Store a null clazz inside the filter; calling filter will cause NPE
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // Any call to filter triggers this.clazz.equals(...), which throws NPE
        filter.filter(String.class, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMethodNameThrowsWhenFiltering() {
        // Store a null methodName inside the filter; calling filter will cause NPE
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // Any call to filter triggers this.methodName.equals(...), which throws NPE
        filter.filter(String.class, "anyMethod");
    }

    // -----------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -----------------------------------------------------------------

    @Test
    public void testFilterTrueMatchesUsingHamcrest() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertThat("filter should match exact class and method name",
                filter.filter(Integer.class, "intValue"), is(true));
    }

    @Test
    public void testFilterFalseMismatchedUsingHamcrest() {
        NamedMethodFilter filter = new NamedMethodFilter(Integer.class, "intValue");
        assertThat("filter should not match when class differs",
                filter.filter(Long.class, "intValue"), is(false));
        assertThat("filter should not match when method name differs",
                filter.filter(Integer.class, "hashCode"), is(false));
    }
}
