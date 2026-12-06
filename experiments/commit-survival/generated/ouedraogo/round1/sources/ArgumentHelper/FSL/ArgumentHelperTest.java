package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* ----------------------------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTrue_WithBooleanValues() {
        assertTrue("Boolean TRUE should be true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse("Boolean FALSE should be false", ArgumentHelper.isTrue(Boolean.FALSE));
        // also test a Boolean object that is not the constant TRUE
        Boolean anotherTrue = new Boolean(true);
        assertTrue("new Boolean(true) should be true", ArgumentHelper.isTrue(anotherTrue));
        Boolean anotherFalse = new Boolean(false);
        assertFalse("new Boolean(false) should be false", ArgumentHelper.isTrue(anotherFalse));
    }

    @Test
    public void testIsTrue_WithStringValues() {
        assertTrue("String \"true\" (lowercase) should be true", ArgumentHelper.isTrue("true"));
        assertTrue("String \"TRUE\" (uppercase) should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("String \"TrUe\" (mixed case) should be true", ArgumentHelper.isTrue("TrUe"));
        assertFalse("String \"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("String \"yes\" should be false", ArgumentHelper.isTrue("yes"));
        assertFalse("String \"\" (empty) should be false", ArgumentHelper.isTrue(""));
        assertFalse("String null should be false", ArgumentHelper.isTrue((String) null));
    }

    @Test
    public void testIsTrue_WithNumberValues() {
        // Positive integers
        assertTrue("Integer 1 should be true", ArgumentHelper.isTrue(Integer.valueOf(1)));
        // Zero integer
        assertFalse("Integer 0 should be false", ArgumentHelper.isTrue(Integer.valueOf(0)));
        // Positive long
        assertTrue("Long 123L should be true", ArgumentHelper.isTrue(Long.valueOf(123L)));
        // Zero long
        assertFalse("Long 0L should be false", ArgumentHelper.isTrue(Long.valueOf(0L)));
        // Positive double (non‑zero integer part)
        assertTrue("Double 5.5 should be true (intValue 5)", ArgumentHelper.isTrue(Double.valueOf(5.5)));
        // Zero double (intValue 0)
        assertFalse("Double 0.0 should be false (intValue 0)", ArgumentHelper.isTrue(Double.valueOf(0.0)));
        // Double less than 1 but non‑zero (intValue 0) – per implementation this is false
        assertFalse("Double 0.5 should be false (intValue 0)", ArgumentHelper.isTrue(Double.valueOf(0.5)));
        // Negative non‑zero double
        assertTrue("Double -3.2 should be true (intValue -3)", ArgumentHelper.isTrue(Double.valueOf(-3.2)));
    }

    @Test
    public void testIsTrue_WithOtherObjectTypes() {
        Object someObject = new Object();
        assertFalse("Arbitrary Object should be false", ArgumentHelper.isTrue(someObject));
        assertFalse("null should be false", ArgumentHelper.isTrue(null));
    }

    /* ----------------------------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetNumberWithDefault_NullInputReturnsDefault() {
        Number defaultNumber = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultNumber);
        assertSame("When input is null, should return the default instance", defaultNumber, result);
    }

    @Test
    public void testGetNumberWithDefault_NonNullNumberReturnsSameInstance() {
        Number supplied = Double.valueOf(3.14);
        Number defaultNumber = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, defaultNumber);
        assertSame("When input is a Number, should return the same instance", supplied, result);
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsReturnedWhenInputIsNullEvenIfDefaultIsNull() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("Both arguments null should result in null", result);
    }

    @Test
    public void testGetNumberWithDefault_NonNumberInputThrowsClassCastException() {
        Object notANumber = "not a number";
        try {
            // This cast is unchecked in the method; we expect a ClassCastException.
            ArgumentHelper.getNumberWithDefault(notANumber, Integer.valueOf(1));
            fail("Expected ClassCastException when non‑Number is supplied as first argument");
        } catch (ClassCastException expected) {
            // Expected path
            assertThat(expected.getMessage(), containsString("java.lang.String"));
        }
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsReturnedWhenInputIsNullAndDefaultIsMutable() {
        // Use a mutable Number subclass (e.g., java.math.BigDecimal) to ensure the exact instance is returned.
        java.math.BigDecimal defaultDecimal = new java.math.BigDecimal("123.456");
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultDecimal);
        assertSame("Should return the exact default BigDecimal instance", defaultDecimal, result);
    }
}
