package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArgumentHelper}.
 */
public class ArgumentHelperTest {

    /* ==================== Tests for isTrue(Object) ==================== */

    @Test
    public void testIsTrue_WithBooleanTrue_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void testIsTrue_WithBooleanFalse_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void testIsTrue_WithStringTrue_VariousCases_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void testIsTrue_WithStringNotTrue_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue("1"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue((String) null));
    }

    @Test
    public void testIsTrue_WithNumberNonZero_ReturnsTrue() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-3L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(2.5)));
        assertTrue(ArgumentHelper.isTrue(Float.valueOf(-0.1f)));
    }

    @Test
    public void testIsTrue_WithNumberZero_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
        assertFalse(ArgumentHelper.isTrue(Float.valueOf(0.0f)));
    }

    @Test
    public void testIsTrue_WithOtherObject_ReturnsFalse() {
        Object dummy = new Object();
        assertFalse(ArgumentHelper.isTrue(dummy));
    }

    @Test
    public void testIsTrue_WithNull_ReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    /* ==================== Tests for getNumberWithDefault(Object, Number) ==================== */

    @Test
    public void testGetNumberWithDefault_WhenObjectIsNull_ReturnsDefault() {
        Number defaultNumber = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultNumber);
        assertSame("Should return the exact default instance", defaultNumber, result);
    }

    @Test
    public void testGetNumberWithDefault_WhenObjectIsNumber_ReturnsObjectItself() {
        Number supplied = Long.valueOf(123L);
        Number defaultNumber = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, defaultNumber);
        assertSame("Should return the supplied number instance", supplied, result);
    }

    @Test
    public void testGetNumberWithDefault_WhenDefaultIsNull_AndObjectIsNull_ReturnsNull() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull(result);
    }

    @Test
    public void testGetNumberWithDefault_WhenObjectIsNotNumber_ThrowsClassCastException() {
        Object notANumber = "not a number";
        try {
            ArgumentHelper.getNumberWithDefault(notANumber, Integer.valueOf(1));
            fail("Expected ClassCastException because the supplied object is not a Number");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }

    @Test
    public void testGetNumberWithDefault_WithDifferentNumberTypes() {
        Number intNum = Integer.valueOf(7);
        Number resultInt = ArgumentHelper.getNumberWithDefault(intNum, null);
        assertEquals(Integer.valueOf(7), resultInt);

        Number doubleNum = Double.valueOf(3.14);
        Number resultDouble = ArgumentHelper.getNumberWithDefault(doubleNum, null);
        assertEquals(Double.valueOf(3.14), resultDouble);
    }
}
