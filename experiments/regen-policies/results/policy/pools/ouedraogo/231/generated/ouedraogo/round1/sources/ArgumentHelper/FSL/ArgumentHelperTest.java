package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* -------------------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ------------------------------------------------------------- */

    @Test
    public void testIsTrueWithBooleanValues() {
        // true Boolean
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
        // false Boolean
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
        // non‑Boolean but Boolean subclass (should be treated as Boolean)
        assertTrue(ArgumentHelper.isTrue(new Boolean(true)));
        assertFalse(ArgumentHelper.isTrue(new Boolean(false)));
    }

    @Test
    public void testIsTrueWithStringValues() {
        // exact "true" (any case)
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
        // other strings should be false
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue("  true  ")); // spaces make it not equal ignoring case
    }

    @Test
    public void testIsTrueWithNumberValues() {
        // non‑zero numbers are true
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-42L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.0001)));
        // zero is false
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Float.valueOf(0.0f)));
    }

    @Test
    public void testIsTrueWithOtherObjectTypes() {
        // null is false
        assertFalse(ArgumentHelper.isTrue(null));
        // an arbitrary object that is not Boolean, String or Number
        Object obj = new Object();
        assertFalse(ArgumentHelper.isTrue(obj));
    }

    /* -------------------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ------------------------------------------------------------- */

    @Test
    public void testGetNumberWithDefaultWhenObjectIsNull() {
        Number def = Integer.valueOf(10);
        Number result = ArgumentHelper.getNumberWithDefault(null, def);
        assertSame("Should return the default instance when input is null", def, result);
    }

    @Test
    public void testGetNumberWithDefaultWhenObjectIsNumber() {
        Number supplied = Double.valueOf(3.14);
        Number def = Integer.valueOf(99);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, def);
        // the method returns the supplied object unchanged
        assertSame("Should return the supplied Number when it is non‑null", supplied, result);
    }

    @Test
    public void testGetNumberWithDefaultPreservesNumberSubclass() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number doubleNum = Double.valueOf(2.71828);

        assertEquals(Integer.class, ArgumentHelper.getNumberWithDefault(intNum, 0).getClass());
        assertEquals(Long.class, ArgumentHelper.getNumberWithDefault(longNum, 0L).getClass());
        assertEquals(Double.class, ArgumentHelper.getNumberWithDefault(doubleNum, 0.0).getClass());
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefaultThrowsWhenNotNumber() {
        // Passing a non‑Number object should cause a ClassCastException
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void testGetNumberWithDefaultDefaultIsReturnedEvenIfItIsNull() {
        // When the supplied object is null, the method returns the default even if default is null
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("Result should be null when both arguments are null", result);
    }
}
