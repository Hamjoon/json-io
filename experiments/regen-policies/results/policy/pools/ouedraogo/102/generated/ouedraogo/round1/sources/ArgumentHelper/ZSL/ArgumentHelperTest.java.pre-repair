package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    // ----------------------------------------------------------------------
    // Tests for ArgumentHelper.isTrue(Object)
    // ----------------------------------------------------------------------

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
        assertFalse(ArgumentHelper.isTrue("any other text"));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(1));               // Integer
        assertTrue(ArgumentHelper.isTrue(-5));              // Negative int
        assertTrue(ArgumentHelper.isTrue(0.1));             // Double non‑zero
        assertTrue(ArgumentHelper.isTrue(123456789L));      // Long
        assertTrue(ArgumentHelper.isTrue(Byte.valueOf((byte)2)));
        assertTrue(ArgumentHelper.isTrue(Short.valueOf((short)-3)));
    }

    @Test
    public void testIsTrue_WithNumberZero_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(0));               // Integer zero
        assertFalse(ArgumentHelper.isTrue(0L));              // Long zero
        assertFalse(ArgumentHelper.isTrue(0.0));             // Double zero
        assertFalse(ArgumentHelper.isTrue(Float.valueOf(0f)));
        assertFalse(ArgumentHelper.isTrue(Byte.valueOf((byte)0)));
        assertFalse(ArgumentHelper.isTrue(Short.valueOf((short)0)));
    }

    @Test
    public void testIsTrue_WithNull_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrue_WithUnsupportedType_ReturnsFalse() {
        // An object that is not Boolean, String, or Number should yield false
        Object dummy = new Object();
        assertFalse(ArgumentHelper.isTrue(dummy));
    }

    // ----------------------------------------------------------------------
    // Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
    // ----------------------------------------------------------------------

    @Test
    public void testGetNumberWithDefault_NullInput_ReturnsDefault() {
        Number defaultVal = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertSame("Should return the exact default instance", defaultVal, result);
    }

    @Test
    public void testGetNumberWithDefault_NullInputAndNullDefault_ReturnsNull() {
        assertNull(ArgumentHelper.getNumberWithDefault(null, null));
    }

    @Test
    public void testGetNumberWithDefault_WithInteger_ReturnsSameInstance() {
        Integer input = Integer.valueOf(7);
        Number result = ArgumentHelper.getNumberWithDefault(input, Integer.valueOf(99));
        assertSame("Should return the original Integer instance", input, result);
    }

    @Test
    public void testGetNumberWithDefault_WithLong_ReturnsSameInstance() {
        Long input = Long.valueOf(123456789L);
        Number result = ArgumentHelper.getNumberWithDefault(input, Long.valueOf(0L));
        assertSame(input, result);
    }

    @Test
    public void testGetNumberWithDefault_WithDouble_ReturnsSameInstance() {
        Double input = Double.valueOf(3.1415);
        Number result = ArgumentHelper.getNumberWithDefault(input, Double.valueOf(0.0));
        assertSame(input, result);
    }

    @Test
    public void testGetNumberWithDefault_WithDifferentDefault_IgnoredWhenInputNonNull() {
        Integer input = Integer.valueOf(10);
        Number defaultVal = Integer.valueOf(20);
        Number result = ArgumentHelper.getNumberWithDefault(input, defaultVal);
        assertEquals("Result should be the input value, not the default", input.intValue(), result.intValue());
        assertNotSame("Result should not be the default instance", defaultVal, result);
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_WithNonNumberThrowsClassCastException() {
        // The method casts the object to Number without checking.
        // Supplying a String should trigger a ClassCastException.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(0));
    }

    @Test
    public void testGetNumberWithDefault_WithFloatingPointZeroAndDefault() {
        Float input = Float.valueOf(0f);
        Number defaultVal = Double.valueOf(1.0);
        Number result = ArgumentHelper.getNumberWithDefault(input, defaultVal);
        assertSame("Should return the Float instance even if its value is zero", input, result);
        assertEquals(0f, result.floatValue(), 0f);
    }

    // Additional sanity check: ensure that the method does not modify the default object.
    @Test
    public void testGetNumberWithDefault_DefaultObjectIsUnchanged() {
        Integer defaultVal = Integer.valueOf(55);
        Integer input = Integer.valueOf(5);
        Number result = ArgumentHelper.getNumberWithDefault(input, defaultVal);
        assertEquals("Default value should remain unchanged", 55, defaultVal.intValue());
        assertEquals("Result should reflect input value", 5, result.intValue());
    }
}
