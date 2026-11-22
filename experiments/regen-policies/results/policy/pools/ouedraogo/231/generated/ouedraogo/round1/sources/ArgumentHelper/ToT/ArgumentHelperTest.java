package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArgumentHelper}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical true/false values for {@code isTrue}</li>
 *   <li>Case‑insensitivity for String inputs</li>
 *   <li>Numeric handling (zero vs. non‑zero, positive, negative, different Number subclasses)</li>
 *   <li>Unsupported types (null, arbitrary objects)</li>
 *   <li>Default handling and casting behaviour of {@code getNumberWithDefault}</li>
 *   <li>Error scenario where a non‑Number is supplied to {@code getNumberWithDefault}</li>
 * </ul>
 * No mocking frameworks are required; only standard JDK and JUnit/Hamcrest classes are used.
 */
public class ArgumentHelperTest {

    /* -------------------------------------------------------------
     * Tests for ArgumentHelper.isTrue(Object)
     * ----------------------------------------------------------- */

    @Test
    public void isTrueWithBooleanTrue() {
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
    }

    @Test
    public void isTrueWithBooleanFalse() {
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
    }

    @Test
    public void isTrueWithStringTrueVariousCases() {
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
    }

    @Test
    public void isTrueWithStringNotTrue() {
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue("  true  ")); // spaces make it not equalIgnoreCase
    }

    @Test
    public void isTrueWithNumberNonZero() {
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-42L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(0.0001)));
        assertTrue(ArgumentHelper.isTrue(Float.valueOf(-3.14f)));
    }

    @Test
    public void isTrueWithNumberZero() {
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
        assertFalse(ArgumentHelper.isTrue(Float.valueOf(0.0f)));
    }

    @Test
    public void isTrueWithNullReturnsFalse() {
        assertFalse(ArgumentHelper.isTrue(null));
    }

    @Test
    public void isTrueWithUnsupportedObjectReturnsFalse() {
        Object someObject = new Object();
        assertFalse(ArgumentHelper.isTrue(someObject));
    }

    /* -------------------------------------------------------------
     * Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ----------------------------------------------------------- */

    @Test
    public void getNumberWithDefaultWhenObjectIsNullReturnsDefault() {
        Number def = Integer.valueOf(99);
        Number result = ArgumentHelper.getNumberWithDefault(null, def);
        assertSame("Should return the exact default instance", def, result);
    }

    @Test
    public void getNumberWithDefaultWhenObjectIsNumberReturnsObjectItself() {
        Number supplied = Double.valueOf(12.34);
        Number def = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, def);
        assertSame("Should return the supplied Number instance, not the default", supplied, result);
    }

    @Test
    public void getNumberWithDefaultWorksWithVariousNumberSubtypes() {
        Number intNum = Integer.valueOf(7);
        Number longNum = Long.valueOf(123456789L);
        Number floatNum = Float.valueOf(3.14f);
        Number defaultNum = Byte.valueOf((byte) 1);

        assertSame(intNum, ArgumentHelper.getNumberWithDefault(intNum, defaultNum));
        assertSame(longNum, ArgumentHelper.getNumberWithDefault(longNum, defaultNum));
        assertSame(floatNum, ArgumentHelper.getNumberWithDefault(floatNum, defaultNum));
    }

    @Test
    public void getNumberWithDefaultWhenDefaultIsNullAndObjectIsNullReturnsNull() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull(result);
    }

    @Test(expected = ClassCastException.class)
    public void getNumberWithDefaultWhenObjectIsNotNumberThrowsClassCastException() {
        // Supplying a non‑Number (e.g., a String) should cause a ClassCastException
        ArgumentHelper.getNumberWithDefault("not a number", Integer.valueOf(10));
    }

    @Test
    public void getNumberWithDefaultDoesNotModifyReturnedNumber() {
        Number supplied = Integer.valueOf(5);
        Number result = ArgumentHelper.getNumberWithDefault(supplied, Integer.valueOf(0));
        // Numbers are immutable; verify the value is unchanged
        assertEquals(5, result.intValue());
    }

    /* -------------------------------------------------------------
     * Combined behaviour sanity check
     * ----------------------------------------------------------- */

    @Test
    public void isTrueAndGetNumberWithDefaultCombinedScenario() {
        // Use a Number that represents a true condition (non‑zero)
        Number trueNumber = Integer.valueOf(2);
        assertTrue(ArgumentHelper.isTrue(trueNumber));

        // Retrieve the same number via getNumberWithDefault
        Number retrieved = ArgumentHelper.getNumberWithDefault(trueNumber, Integer.valueOf(0));
        assertSame(trueNumber, retrieved);
    }
}
