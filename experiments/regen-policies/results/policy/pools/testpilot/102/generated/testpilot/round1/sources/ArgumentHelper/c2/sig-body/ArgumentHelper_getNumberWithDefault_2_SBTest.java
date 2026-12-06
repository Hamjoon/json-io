package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArgumentHelper_getNumberWithDefault_2_SBTest {

    @Test
    public void testGetNumberWithDefault() {
        // 1. When the object is null, the default value should be returned (including null defaults)
        Number defaultInt = Integer.valueOf(42);
        assertSame("Null input should return the provided default", defaultInt,
                ArgumentHelper.getNumberWithDefault(null, defaultInt));

        assertNull("Null input with null default should return null",
                ArgumentHelper.getNumberWithDefault(null, null));

        // 2. When the object is a Number, the same instance should be returned (no conversion)
        Double inputDouble = Double.valueOf(3.1415);
        Number resultDouble = ArgumentHelper.getNumberWithDefault(inputDouble, Integer.valueOf(0));
        assertSame("Number input should be returned unchanged", inputDouble, resultDouble);
        assertTrue("Returned value should be a Double", resultDouble instanceof Double);
        assertEquals("Returned Double should have the same value", inputDouble, resultDouble);

        // 3. Different Number subclasses should also be returned unchanged
        java.math.BigDecimal bigDecimal = new java.math.BigDecimal("123.456");
        Number resultBigDecimal = ArgumentHelper.getNumberWithDefault(bigDecimal, Long.valueOf(1L));
        assertSame("BigDecimal input should be returned unchanged", bigDecimal, resultBigDecimal);
        assertTrue("Returned value should be a BigDecimal", resultBigDecimal instanceof java.math.BigDecimal);

        // 4. When the object is not a Number, a ClassCastException must be thrown
        Object notANumber = "I am not a number";
        try {
            ArgumentHelper.getNumberWithDefault(notANumber, Integer.valueOf(99));
            fail("Expected ClassCastException when non‑Number object is supplied");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the offending class name
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
