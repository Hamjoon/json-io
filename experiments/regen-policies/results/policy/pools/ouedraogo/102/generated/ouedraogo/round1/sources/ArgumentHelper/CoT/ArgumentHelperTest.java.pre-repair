package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    // -----------------------------------------------------------------
    //  Public methods extracted from ArgumentHelper
    // -----------------------------------------------------------------
    // 1. public static boolean isTrue(Object setting)
    // 2. public static Number getNumberWithDefault(Object o, Number def)

    // -----------------------------------------------------------------
    //  Basic functional tests for isTrue(Object)
    // -----------------------------------------------------------------
    @Test
    public void testIsTrue_WithBooleanTrue_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrue_WithBooleanFalse_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrue_WithStringTrue_IgnoresCase_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrue_WithStringFalse_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("anyOther"));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.1)));
    }

    @Test
    public void testIsTrue_WithNumberZero_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void testIsTrue_WithNull_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrue_WithUnsupportedType_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(new int[]{1,2,3}));
    }

    // -----------------------------------------------------------------
    //  Basic functional tests for getNumberWithDefault(Object, Number)
    // -----------------------------------------------------------------
    @Test
    public void testGetNumberWithDefault_NullObject_ReturnsDefault() {
        Number defaultVal = Integer.valueOf(42);
        assertSame(defaultVal, ArgumentHelper.getNumberWithDefault(null, defaultVal));
    }

    @Test
    public void testGetNumberWithDefault_NonNullNumber_ReturnsObjectItself() {
        Number supplied = Double.valueOf(3.14);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        assertSame(supplied, result);
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsNull_ReturnsNullWhenObjectIsNull() {
        assertNull(ArgumentHelper.getNumberWithDefault(null, null));
    }

    // -----------------------------------------------------------------
    //  Edge‑case & exception tests for getNumberWithDefault(Object, Number)
    // -----------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_ObjectNotNumber_ThrowsClassCastException() {
        // The method performs an unchecked cast to Number, so passing a non‑Number should fail.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void testGetNumberWithDefault_ObjectIsNumberSubclass_ReturnsExactInstance() {
        // Using a custom Number subclass to ensure the raw reference is returned unchanged.
        Number custom = new Number() {
            @Override public int intValue() { return 7; }
            @Override public long longValue() { return 7L; }
            @Override public float floatValue() { return 7f; }
            @Override public double doubleValue() { return 7.0; }
        };
        Number result = ArgumentHelper.getNumberWithDefault(custom, Integer.valueOf(0));
        assertSame(custom, result);
    }

    @Test
    public void testGetNumberWithDefault_NullObject_WithNonNullDefault_ReturnsDefaultEvenIfDefaultIsZero() {
        Number defaultZero = Integer.valueOf(0);
        assertSame(defaultZero, ArgumentHelper.getNumberWithDefault(null, defaultZero));
    }

    // -----------------------------------------------------------------
    //  Additional sanity checks combining both helpers
    // -----------------------------------------------------------------
    @Test
    public void testCombinedIsTrueAndGetNumberWithDefault_TrueStringAndNumber() {
        Object setting = "true";
        assertTrue(ArgumentHelper.isTrue(setting));

        Number def = Integer.valueOf(10);
        Number result = ArgumentHelper.getNumberWithDefault(setting, def);
        // Even though 'setting' is a String, getNumberWithDefault will try to cast it,
        // leading to ClassCastException. We verify the exception is thrown.
        try {
            ArgumentHelper.getNumberWithDefault(setting, def);
            fail("Expected ClassCastException when casting a non‑Number to Number");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
