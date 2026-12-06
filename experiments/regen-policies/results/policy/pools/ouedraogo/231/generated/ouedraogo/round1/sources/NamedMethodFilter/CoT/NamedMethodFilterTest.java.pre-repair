package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testFilterReturnsTrueWhenBothMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertTrue("filter should return true when class and method name match",
                filter.filter(String.class, "toString"));
    }

    @Test
    public void testFilterReturnsFalseWhenClassDoesNotMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("filter should return false when class does not match",
                filter.filter(Integer.class, "toString"));
    }

    @Test
    public void testFilterReturnsFalseWhenMethodNameDoesNotMatch() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("filter should return false when method name does not match",
                filter.filter(String.class, "length"));
    }

    @Test
    public void testFilterReturnsFalseWhenClazzArgumentIsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("filter should return false when clazz argument is null",
                filter.filter(null, "toString"));
    }

    @Test
    public void testFilterReturnsFalseWhenMethodNameArgumentIsNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("filter should return false when methodName argument is null",
                filter.filter(String.class, null));
    }

    @Test
    public void testFilterReturnsFalseWhenBothArgumentsAreNull() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        assertFalse("filter should return false when both arguments are null",
                filter.filter(null, null));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNPEWhenStoredClazzIsNull() {
        // stored clazz is null, stored methodName is non‑null
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // any non‑null clazz argument triggers NPE inside filter()
        filter.filter(String.class, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNPEWhenStoredMethodNameIsNull() {
        // stored methodName is null, stored clazz is non‑null
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);
        // any non‑null methodName argument triggers NPE inside filter()
        filter.filter(String.class, "toString");
    }

    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNPEWhenBothStoredValuesAreNull() {
        // both stored values are null
        NamedMethodFilter filter = new NamedMethodFilter(null, null);
        // calling filter with any non‑null arguments will cause NPE on the first equals()
        filter.filter(String.class, "toString");
    }

    @Test
    public void testFilterReturnsFalseWhenArgumentsDoNotMatchStoredValues() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        // both arguments are non‑null but do not match the stored ones
        assertFalse(filter.filter(Integer.class, "length"));
    }

    @Test
    public void testFilterHandlesBothArgumentsNullGracefully() {
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "toString");
        // The guard clause should return false without throwing
        assertFalse(filter.filter(null, null));
    }
}
