package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    // ----------------------------------------------------------------------
    // Tests for ArgumentHelper.isTrue(Object)
    // ----------------------------------------------------------------------
    @Test
    public void testIsTrue_WithBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrue_WithBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrue_WithStringTrueVariousCases() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrue_WithStringFalseAndOtherValues() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue("   true   ")); // spaces make it not equalIgnoreCase
    }

    @Test
    public void testIsTrue_WithNumberNonZero() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.0001)));
        assertTrue(ArgumentHelper.isTrue(Float.valueOf(-0.5f)));
        assertTrue(ArgumentHelper.isTrue(Short.valueOf((short) 2)));
        assertTrue(ArgumentHelper.isTrue(Byte.valueOf((byte) -1)));
    }

    @Test
    public void testIsTrue_WithNumberZero() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
        assertFalse(ArgumentHelper.isTrue(Float.valueOf(0.0f)));
        assertFalse(ArgumentHelper.isTrue(Short.valueOf((short) 0)));
        assertFalse(ArgumentHelper.isTrue(Byte.valueOf((byte) 0)));
    }

    @Test
    public void testIsTrue_WithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrue_WithUnsupportedTypes() {
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(new int[]{1, 2, 3}));
        assertFalse(ArgumentHelper.isTrue(new java.util.Date()));
    }

    // ----------------------------------------------------------------------
    // Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
    // ----------------------------------------------------------------------
    @Test
    public void testGetNumberWithDefault_NullInputReturnsDefault() {
        Number defaultVal = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertSame("Should return the exact default instance when input is null", defaultVal, result);
    }

    @Test
    public void testGetNumberWithDefault_NullInputAndNullDefault() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("When both input and default are null, result should be null", result);
    }

    @Test
    public void testGetNumberWithDefault_ReturnsProvidedNumber_Unchanged() {
        Number provided = Double.valueOf(3.14);
        Number result = ArgumentHelper.getNumberWithDefault(provided, Integer.valueOf(0));
        assertSame("Should return the same instance that was supplied", provided, result);
    }

    @Test
    public void testGetNumberWithDefault_WithVariousNumberSubtypes() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number floatNum = Float.valueOf(2.5f);
        Number bigDecimalNum = new java.math.BigDecimal("99.99");

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, null));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, null));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, null));
        assertSame(bigDecimalNum, ArgumentHelper.getNumberWithDefault(bigDecimalNum, null));
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_NonNumberThrowsClassCastException() {
        // The method blindly casts the object to Number; a non‑Number should cause a ClassCastException.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(0));
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsReturnedWhenObjectIsNullEvenIfDefaultIsZero() {
        Number result = ArgumentHelper.getNumberWithDefault(null, Integer.valueOf(0));
        assertEquals(Integer.valueOf(0), result);
    }

    // Additional sanity check: ensure that the method does not modify the default value.
    @Test
    public void testGetNumberWithDefault_DefaultObjectIsUnchanged() {
        Integer defaultVal = Integer.valueOf(99);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertEquals(Integer.valueOf(99), result);
        // Verify that the returned reference is the same as the default (no copying)
        assertSame(defaultVal, result);
    }
}
