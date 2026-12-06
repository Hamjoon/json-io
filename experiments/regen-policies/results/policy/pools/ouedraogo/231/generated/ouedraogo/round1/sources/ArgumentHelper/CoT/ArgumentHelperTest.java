package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArgumentHelperTest {

    /* ----------------------------------------------------------------------
     * Public methods in ArgumentHelper
     * ----------------------------------------------------------------------
     * 1. public static boolean isTrue(Object setting)
     * 2. public static Number getNumberWithDefault(Object o, Number def)
     * ---------------------------------------------------------------------- */

    /* -------------------------- isTrue() basic tests -------------------------- */

    @Test
    public void testIsTrue_WithBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrue_WithBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrue_WithStringTrue_LowerCase() {
        assertTrue(ArgumentHelper.isTrue("true"));
    }

    @Test
    public void testIsTrue_WithStringTrue_MixedCase() {
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrue_WithStringFalse() {
        assertFalse(ArgumentHelper.isTrue("false"));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_Integer() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
    }

    @Test
    public void testIsTrue_WithNumberZero_Integer() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_Long() {
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
    }

    @Test
    public void testIsTrue_WithNumberZero_Long() {
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_Double() {
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.0001)));
    }

    @Test
    public void testIsTrue_WithNumberZero_Double() {
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void testIsTrue_WithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrue_WithUnsupportedObject() {
        Object obj = new Object();
        assertFalse(ArgumentHelper.isTrue(obj));
    }

    /* ----------------------- getNumberWithDefault() basic tests ----------------------- */

    @Test
    public void testGetNumberWithDefault_NullInputReturnsDefault() {
        Number defaultVal = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertSame("When the first argument is null the default should be returned unchanged",
                defaultVal, result);
    }

    @Test
    public void testGetNumberWithDefault_NonNullReturnsSameInstance() {
        Number supplied = Double.valueOf(3.14);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        assertSame("When the first argument is non‑null it should be returned directly",
                supplied, result);
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsNullAndInputIsNull() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("Both parameters null should result in null", result);
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_InputNotNumberThrowsClassCastException() {
        // The method casts the first argument to Number without checking; a non‑Number causes CCE.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void testGetNumberWithDefault_InputIsNumberSubclass() {
        // Use a subclass of Number (e.g., java.math.BigDecimal) to ensure casting works.
        Number supplied = new java.math.BigDecimal("123.456");
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        assertSame(supplied, result);
    }
}
