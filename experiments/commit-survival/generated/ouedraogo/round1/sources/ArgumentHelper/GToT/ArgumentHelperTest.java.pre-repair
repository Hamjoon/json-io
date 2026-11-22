package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* -------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ------------------------------------------------- */

    @Test
    public void isTrue_WithBooleanTrue_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void isTrue_WithBooleanFalse_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void isTrue_WithStringTrue_IgnoresCase() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void isTrue_WithStringFalse_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("anythingElse"));
    }

    @Test
    public void isTrue_WithNumberNonZero_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.1)));
    }

    @Test
    public void isTrue_WithNumberZero_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void isTrue_WithNull_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void isTrue_WithUnsupportedType_ReturnsFalse() {
        Object someObject = new Object();
        assertFalse(ArgumentHelper.isTrue(someObject));
    }

    /* -------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ------------------------------------------------- */

    @Test
    public void getNumberWithDefault_NullObject_ReturnsDefault() {
        Number def = Integer.valueOf(42);
        assertEquals(def, ArgumentHelper.getNumberWithDefault(null, def));
    }

    @Test
    public void getNumberWithDefault_NonNullNumber_ReturnsObjectItself() {
        Number supplied = Double.valueOf(3.14);
        Number def = Integer.valueOf(0);
        assertEquals(supplied, ArgumentHelper.getNumberWithDefault(supplied, def));
    }

    @Test
    public void getNumberWithDefault_NullDefault_ReturnsNullWhenObjectIsNull() {
        assertNull(ArgumentHelper.getNumberWithDefault(null, null));
    }

    @Test(expected = ClassCastException.class)
    public void getNumberWithDefault_NonNumberObject_ThrowsClassCastException() {
        // The method blindly casts the non‑null argument to Number,
        // so a ClassCastException is expected.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void getNumberWithDefault_DifferentNumberTypes_Preserved() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(7L);
        Number floatNum = Float.valueOf(7.0f);
        Number def = Integer.valueOf(-1);

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, def));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, def));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, def));
    }

    @Test
    public void getNumberWithDefault_ObjectIsNumberButSubclass_NumberReturned() {
        // java.math.BigDecimal is a subclass of Number
        Number bigDec = new java.math.BigDecimal("123.45");
        Number def = Integer.valueOf(0);
        assertEquals(bigDec, ArgumentHelper.getNumberWithDefault(bigDec, def));
    }
}
