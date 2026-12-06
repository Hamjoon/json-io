package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* ----------------------------------------------------------------------
     * Public methods extracted from ArgumentHelper
     * ----------------------------------------------------------------------
     * 1. public static boolean isTrue(Object setting)
     * 2. public static Number getNumberWithDefault(Object o, Number def)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * Basic test cases for isTrue(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTrue_WithBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrue_WithBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrue_WithStringTrueLowerCase() {
        assertTrue(ArgumentHelper.isTrue("true"));
    }

    @Test
    public void testIsTrue_WithStringTrueMixedCase() {
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrue_WithStringFalse() {
        assertFalse(ArgumentHelper.isTrue("false"));
    }

    @Test
    public void testIsTrue_WithNumberZero() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void testIsTrue_WithNumberPositive() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L))); // negative non‑zero is also true
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.0001)));
    }

    @Test
    public void testIsTrue_WithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrue_WithUnsupportedObject() {
        Object dummy = new Object();
        assertFalse(ArgumentHelper.isTrue(dummy));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception tests for isTrue(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTrue_WithStringNonBoolean() {
        assertFalse(ArgumentHelper.isTrue("yes"));
    }

    @Test
    public void testIsTrue_WithNumberSubclass() {
        Number custom = new Number() {
            @Override public int intValue() { return 7; }
            @Override public long longValue() { return 7L; }
            @Override public float floatValue() { return 7f; }
            @Override public double doubleValue() { return 7.0; }
        };
        assertTrue(ArgumentHelper.isTrue(custom));
    }

    /* ----------------------------------------------------------------------
     * Basic test cases for getNumberWithDefault(Object, Number)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetNumberWithDefault_NullObjectReturnsDefault() {
        Number def = Integer.valueOf(42);
        assertEquals(def, ArgumentHelper.getNumberWithDefault(null, def));
    }

    @Test
    public void testGetNumberWithDefault_NonNullNumberReturned() {
        Number provided = Double.valueOf(3.14);
        Number def = Integer.valueOf(0);
        assertEquals(provided, ArgumentHelper.getNumberWithDefault(provided, def));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception tests for getNumberWithDefault(Object, Number)
     * ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_NonNumberObjectThrowsException() {
        // The method casts the supplied object to Number; a non‑Number should trigger CCE.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsNullWhenObjectIsNull() {
        assertNull(ArgumentHelper.getNumberWithDefault(null, null));
    }

    @Test
    public void testGetNumberWithDefault_ObjectIsNumberButDefaultIsNull() {
        Number provided = Long.valueOf(99L);
        assertEquals(provided, ArgumentHelper.getNumberWithDefault(provided, null));
    }
}
