package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArgumentHelperTest {

    /* -------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ------------------------------------------------- */

    @Test
    public void isTrueReturnsTrueForBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void isTrueReturnsFalseForBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void isTrueHandlesStringTrueCaseInsensitive() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void isTrueReturnsFalseForNonTrueStrings() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue("  true  ")); // spaces make it non‑matching
    }

    @Test
    public void isTrueTreatsNumberZeroAsFalse() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    @Test
    public void isTrueTreatsNonZeroNumberAsTrue() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(-5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(42L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(-0.0001)));
    }

    @Test
    public void isTrueWorksWithSubclassOfNumber() {
        // java.util.concurrent.atomic.AtomicInteger extends Number
        java.util.concurrent.atomic.AtomicInteger atomic = new java.util.concurrent.atomic.AtomicInteger(3);
        assertTrue(ArgumentHelper.isTrue(atomic));

        atomic.set(0);
        assertFalse(ArgumentHelper.isTrue(atomic));
    }

    @Test
    public void isTrueReturnsFalseForUnsupportedTypesAndNull() {
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(null));
    }

    /* -------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ------------------------------------------------- */

    @Test
    public void getNumberWithDefaultReturnsDefaultWhenNull() {
        Number def = Integer.valueOf(99);
        Number result = ArgumentHelper.getNumberWithDefault(null, def);
        assertSame(def, result);
    }

    @Test
    public void getNumberWithDefaultReturnsProvidedNumber() {
        Number supplied = Double.valueOf(3.14);
        Number def = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, def);
        assertSame(supplied, result);
    }

    @Test
    public void getNumberWithDefaultWorksWithDifferentNumberSubtypes() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number floatNum = Float.valueOf(2.5f);

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, longNum));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, floatNum));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, intNum));
    }

    @Test(expected = ClassCastException.class)
    public void getNumberWithDefaultThrowsWhenObjectIsNotNumber() {
        // The method blindly casts; passing a non‑Number should cause CCE.
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(1));
    }

    @Test
    public void getNumberWithDefaultHandlesNumberSubclassesCorrectly() {
        java.math.BigDecimal big = new java.math.BigDecimal("12345.6789");
        Number def = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(big, def);
        assertSame(big, result);
    }
}
