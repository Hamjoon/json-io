package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ArgumentHelper}.
 * These tests cover all logical branches of {@code isTrue} and {@code getNumberWithDefault}.
 */
public class ArgumentHelperTest {

    /* ---------------------------------------------------------------------- */
    /* isTrue() tests */
    /* ---------------------------------------------------------------------- */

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
    public void testIsTrue_WithStringFalseVariousCases() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("FaLsE"));
    }

    @Test
    public void testIsTrue_WithStringNonBoolean() {
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue("1"));
        assertFalse(ArgumentHelper.isTrue(""));
    }

    @Test
    public void testIsTrue_WithNumberZero() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void testIsTrue_WithNumberNonZero() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(-5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(123L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(-0.001)));
    }

    @Test
    public void testIsTrue_WithOtherObjectTypes() {
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(new int[] {1, 2, 3}));
    }

    @Test
    public void testIsTrue_WithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    /* ---------------------------------------------------------------------- */
    /* getNumberWithDefault() tests */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetNumberWithDefault_NullObjectReturnsDefault() {
        Number defaultVal = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertSame("Should return the exact default instance when object is null", defaultVal, result);
    }

    @Test
    public void testGetNumberWithDefault_NullObjectAndNullDefault() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("When both arguments are null the result must be null", result);
    }

    @Test
    public void testGetNumberWithDefault_NonNullNumberReturnedUnchanged() {
        Number supplied = Double.valueOf(3.14);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        assertSame("Should return the supplied Number instance unchanged", supplied, result);
    }

    @Test
    public void testGetNumberWithDefault_DifferentNumberSubtypes() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number floatNum = Float.valueOf(2.5f);

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, Integer.valueOf(0)));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, Long.valueOf(0L)));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, Float.valueOf(0f)));
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefault_NonNumberCausesClassCastException() {
        // The method casts the object to Number without checking; a non‑Number should trigger CCE.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void testGetNumberWithDefault_DefaultIsReturnedWhenObjectIsNullEvenIfDefaultIsZero() {
        Number result = ArgumentHelper.getNumberWithDefault(null, Integer.valueOf(0));
        assertEquals(Integer.valueOf(0), result);
    }
}
