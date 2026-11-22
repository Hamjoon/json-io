package com.cedarsoftware.io;

// required imports
import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* -------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ------------------------------------------------- */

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
    public void testIsTrue_WithStringTrue_UpperCase() {
        assertTrue(ArgumentHelper.isTrue("TRUE"));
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
    public void testIsTrue_WithNumber_NonZero() {
        assertTrue(ArgumentHelper.isTrue(5));               // Integer
        assertTrue(ArgumentHelper.isTrue(-3L));            // Long
        assertTrue(ArgumentHelper.isTrue(2.5f));             // Float
        assertTrue(ArgumentHelper.isTrue(0.0001d));        // Double
    }

    @Test
    public void testIsTrue_WithNumber_Zero() {
        assertFalse(ArgumentHelper.isTrue(0));             // Integer zero
        assertFalse(ArgumentHelper.isTrue(0L));            // Long zero
        assertFalse(ArgumentHelper.isTrue(0.0f));          // Float zero
        assertFalse(ArgumentHelper.isTrue(0.0d));          // Double zero
    }

    @Test
    public void testIsTrue_WithUnsupportedObject() {
        Object someObject = new Object();
        assertFalse(ArgumentHelper.isTrue(someObject));
    }

    @Test
    public void testIsTrue_WithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    /* -------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ------------------------------------------------- */

    @Test
    public void testGetNumberWithDefault_NullInput_ReturnsDefault() {
        Number def = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, def);
        assertSame("Should return the exact default instance", def, result);
    }

    @Test
    public void testGetNumberWithDefault_NonNullNumber_ReturnsInput() {
        Number input = Double.valueOf(3.14);
        Number def = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(input, def);
        assertSame("Should return the exact input instance", input, result);
    }

    @Test
    public void testGetNumberWithDefault_WithVariousNumberSubtypes() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number floatNum = Float.valueOf(1.23f);
        Number doubleNum = Double.valueOf(9.87);
        Number bigIntNum = new java.math.BigInteger("12345678901234567890");

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, 0));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, 0L));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, 0.0f));
        assertSame(doubleNum, ArgumentHelper.getNumberWithDefault(doubleNum, 0.0d));
        assertSame(bigIntNum, ArgumentHelper.getNumberWithDefault(bigIntNum, java.math.BigInteger.ZERO));
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_WithNonNumberObject_ThrowsClassCastException() {
        // The method casts the object to Number without checking its type,
        // so passing a non‑Number should result in a ClassCastException.
        ArgumentHelper.getNumberWithDefault("not a number", 0);
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsNull_AndInputIsNull_ReturnsNull() {
        assertNull(ArgumentHelper.getNumberWithDefault(null, null));
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsNull_AndInputIsNumber_ReturnsInput() {
        Number input = Integer.valueOf(99);
        Number result = ArgumentHelper.getNumberWithDefault(input, null);
        assertSame(input, result);
    }
}
