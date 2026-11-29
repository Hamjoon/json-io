package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_SBTest {

    @Test
    public void testGetNumberWithDefault() {
        // 1. When the object is null the default value should be returned (same instance)
        Integer defaultInt = Integer.valueOf(42);
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultInt);
        assertSame("Expected the default value to be returned when input is null", defaultInt, result);

        // 2. When the object is a Number the same instance should be returned
        Integer inputInt = Integer.valueOf(7);
        result = ArgumentHelper.getNumberWithDefault(inputInt, defaultInt);
        assertSame("Expected the original Number instance to be returned", inputInt, result);

        // 3. Different Number subclasses should be handled correctly
        Double inputDouble = Double.valueOf(3.14);
        result = ArgumentHelper.getNumberWithDefault(inputDouble, defaultInt);
        assertSame("Expected the original Double instance to be returned", inputDouble, result);
        assertEquals("Returned value should equal the input double", inputDouble, result);

        // 4. Passing a non‑Number should cause a ClassCastException
        Object notANumber = "not a number";
        try {
            ArgumentHelper.getNumberWithDefault(notANumber, defaultInt);
            fail("Expected ClassCastException when a non‑Number is supplied");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
