package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArgumentHelper}.
 *
 * <p>The suite is written from the perspective of three independent experts.
 * Each expert contributes a set of test methods that together cover the
 * typical usage, edge‑cases and error scenarios for the two public static
 * methods of {@code ArgumentHelper}.</p>
 *
 * <p>All tests use only the public API of {@code ArgumentHelper} and core
 * JDK classes – no mocking frameworks or external libraries are required.</p>
 */
public class ArgumentHelperTest {

    /* -------------------------------------------------------------
     *  Tests for ArgumentHelper.isTrue(Object)
     * ------------------------------------------------------------- */

    /**
     * Expert A – Boolean handling.
     * Verifies that a Boolean true returns true and Boolean false returns false.
     */
    @Test
    public void isTrue_ShouldRecognizeBooleanValues() {
        assertTrue("Boolean.TRUE must be interpreted as true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse("Boolean.FALSE must be interpreted as false", ArgumentHelper.isTrue(Boolean.FALSE));
    }

    /**
     * Expert B – String handling (case‑insensitive).
     * Checks the accepted string representations of true and false, as well
     * as non‑boolean strings.
     */
    @Test
    public void isTrue_ShouldRecognizeStringValues() {
        // Positive cases (any case)
        assertTrue("String \"true\" (lowercase) must be true",
                ArgumentHelper.isTrue("true"));
        assertTrue("String \"TRUE\" (uppercase) must be true",
                ArgumentHelper.isTrue("TRUE"));
        assertTrue("String \"TrUe\" (mixed case) must be true",
                ArgumentHelper.isTrue("TrUe"));

        // Negative cases
        assertFalse("String \"false\" must be false", ArgumentHelper.isTrue("false"));
        assertFalse("String \"yes\" must be false", ArgumentHelper.isTrue("yes"));
        assertFalse("Empty string must be false", ArgumentHelper.isTrue(""));
        assertFalse("Null string must be false", ArgumentHelper.isTrue((Object) null));
    }

    /**
     * Expert C – Number handling.
     * Any non‑zero numeric value should be interpreted as true, zero as false.
     */
    @Test
    public void isTrue_ShouldRecognizeNumberValues() {
        // Positive numbers
        assertTrue("Integer 1 must be true", ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue("Long 123456789L must be true", ArgumentHelper.isTrue(Long.valueOf(123456789L)));
        assertTrue("Double 0.5 must be true", ArgumentHelper.isTrue(Double.valueOf(0.5)));

        // Negative numbers (still non‑zero)
        assertTrue("Negative integer -42 must be true", ArgumentHelper.isTrue(Integer.valueOf(-42)));

        // Zero values
        assertFalse("Integer 0 must be false", ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse("Long 0L must be false", ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse("Double 0.0 must be false", ArgumentHelper.isTrue(Double.valueOf(0.0)));
    }

    /**
     * Expert A – Other object types.
     * Objects that are not Boolean, String, or Number must yield false.
     */
    @Test
    public void isTrue_ShouldReturnFalseForUnsupportedTypes() {
        Object dummy = new Object();
        assertFalse("Arbitrary Object must be false", ArgumentHelper.isTrue(dummy));

        // Also test with a custom type that extends Number but overrides intValue()
        Number weirdNumber = new Number() {
            @Override public int intValue() { return 0; }
            @Override public long longValue() { return 0L; }
            @Override public float floatValue() { return 0f; }
            @Override public double doubleValue() { return 0d; }
        };
        // Since intValue() == 0, it should be false
        assertFalse("Anonymous Number with intValue()==0 must be false", ArgumentHelper.isTrue(weirdNumber));
    }

    /* -------------------------------------------------------------
     *  Tests for ArgumentHelper.getNumberWithDefault(Object, Number)
     * ------------------------------------------------------------- */

    /**
     * Expert B – Null input returns the default.
     */
    @Test
    public void getNumberWithDefault_ShouldReturnDefaultWhenInputIsNull() {
        Number defaultValue = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultValue);
        assertSame("When the first argument is null, the exact default instance must be returned",
                defaultValue, result);
    }

    /**
     * Expert C – Non‑null Number returns the same instance.
     */
    @Test
    public void getNumberWithDefault_ShouldReturnInputWhenNotNull() {
        Number input = Double.valueOf(3.1415);
        Number defaultValue = Integer.valueOf(0);
        Number result = ArgumentHelper.getNumberWithDefault(input, defaultValue);
        assertSame("When the first argument is a Number, it must be returned unchanged",
                input, result);
    }

    /**
     * Expert A – Different Number subclasses are handled transparently.
     */
    @Test
    public void getNumberWithDefault_ShouldHandleVariousNumberSubclasses() {
        Number[] numbers = {
                Byte.valueOf((byte) 7),
                Short.valueOf((short) 8),
                Integer.valueOf(9),
                Long.valueOf(10L),
                Float.valueOf(11.0f),
                Double.valueOf(12.0)
        };
        Number defaultValue = Long.valueOf(-1L);
        for (Number n : numbers) {
            Number result = ArgumentHelper.getNumberWithDefault(n, defaultValue);
            assertSame("Returned Number must be the same instance that was supplied", n, result);
        }
    }

    /**
     * Expert B – Passing a non‑Number (and non‑null) leads to {@code ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void getNumberWithDefault_ShouldThrowClassCastExceptionForInvalidType() {
        Object notANumber = "not a number";
        // The method attempts an unchecked cast; we expect a ClassCastException.
        ArgumentHelper.getNumberWithDefault(notANumber, Integer.valueOf(0));
    }

    /**
     * Expert C – Default value can be null; method must still return null when input is null.
     */
    @Test
    public void getNumberWithDefault_ShouldAllowNullDefault() {
        Number result = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("When both arguments are null, result must be null", result);
    }

    /**
     * Expert A – Verify that the method does not modify the supplied Number.
     * (Immutability test – numbers are immutable, but we confirm reference equality.)
     */
    @Test
    public void getNumberWithDefault_ShouldNotAlterNumberInstance() {
        Integer original = Integer.valueOf(123);
        Number result = ArgumentHelper.getNumberWithDefault(original, Integer.valueOf(0));
        assertSame("Returned instance must be the same as the original (no copying)", original, result);
        // Mutate via reflection would be illegal; this just confirms the reference.
    }
}
