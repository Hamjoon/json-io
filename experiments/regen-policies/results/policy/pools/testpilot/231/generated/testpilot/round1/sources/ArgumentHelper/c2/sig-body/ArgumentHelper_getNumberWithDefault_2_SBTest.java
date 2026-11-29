package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArgumentHelper_getNumberWithDefault_2_SBTest {

    @Test
    public void testGetNumberWithDefault() {
        // 1. When the object is null the default should be returned (same instance)
        Integer defaultInt = 42;
        Number resultNull = ArgumentHelper.getNumberWithDefault(null, defaultInt);
        assertSame("Default value should be returned when input is null", defaultInt, resultNull);

        // 2. When the object is a Number the same instance should be returned, not the default
        Double inputDouble = 3.1415;
        Number resultNumber = ArgumentHelper.getNumberWithDefault(inputDouble, defaultInt);
        assertSame("Input Number should be returned unchanged", inputDouble, resultNumber);
        assertNotEquals("Returned value should not be the default", defaultInt, resultNumber);

        // 3. Verify with another Number subclass (BigDecimal) that the same instance is returned
        java.math.BigDecimal bigDecimal = new java.math.BigDecimal("123.456");
        Number resultBigDecimal = ArgumentHelper.getNumberWithDefault(bigDecimal, defaultInt);
        assertSame("BigDecimal instance should be returned unchanged", bigDecimal, resultBigDecimal);

        // 4. When the object is not a Number a ClassCastException must be thrown
        String notANumber = "not a number";
        try {
            ArgumentHelper.getNumberWithDefault(notANumber, defaultInt);
            fail("Expected ClassCastException when input is not a Number");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the class name
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
