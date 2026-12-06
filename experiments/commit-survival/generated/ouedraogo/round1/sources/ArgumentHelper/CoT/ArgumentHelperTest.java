package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;

/**
 * Unit tests for {@link ArgumentHelper}.
 */
public class ArgumentHelperTest {

    // -----------------------------------------------------------------
    // Tests for ArgumentHelper.isTrue(Object)
    // -----------------------------------------------------------------

    @Test
    public void testIsTrueWithBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrueWithBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrueWithStringTrueCaseInsensitive() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrueWithStringOther() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue("   "));
    }

    @Test
    public void testIsTrueWithNumberNonZero() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(2.718)));
        assertTrue(ArgumentHelper.isTrue(new BigDecimal("123.456")));
    }

    @Test
    public void testIsTrueWithNumberZero() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
        assertFalse(ArgumentHelper.isTrue(new BigDecimal("0")));
        // Edge: 0.5 has intValue() == 0 → should be false
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.5)));
    }

    @Test
    public void testIsTrueWithNull() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void testIsTrueWithOtherObject() {
        Object obj = new Object();
        assertFalse(ArgumentHelper.isTrue(obj));
    }

    // -----------------------------------------------------------------
    // Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
    // -----------------------------------------------------------------

    @Test
    public void testGetNumberWithDefaultWhenNull() {
        Number defaultVal = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultVal);
        assertSame("Should return the supplied default when first argument is null", defaultVal, result);
    }

    @Test
    public void testGetNumberWithDefaultWhenNotNull_Integer() {
        Number supplied = Integer.valueOf(7);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(99));
        assertSame("Should return the supplied Number when not null", supplied, result);
    }

    @Test
    public void testGetNumberWithDefaultWhenNotNull_Double() {
        Number supplied = Double.valueOf(3.14);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Double.valueOf(2.71));
        assertSame(supplied, result);
    }

    @Test
    public void testGetNumberWithDefaultWhenNotNull_BigDecimal() {
        Number supplied = new BigDecimal("12345.6789");
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        assertSame(supplied, result);
    }

    @Test(expected = ClassCastException.class)
    public void testGetNumberWithDefaultThrowsClassCastException() {
        // Passing a non‑Number object should cause a ClassCastException
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(0));
    }
}
