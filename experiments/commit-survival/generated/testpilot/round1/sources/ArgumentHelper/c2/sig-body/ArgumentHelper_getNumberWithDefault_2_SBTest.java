package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_SBTest {

    @Test
    public void testGetNumberWithDefault() {
        // default value to be used when the first argument is null
        Number defaultNumber = Integer.valueOf(10);

        // 1. When the object is null, the default should be returned
        Number resultWhenNull = ArgumentHelper.getNumberWithDefault(null, defaultNumber);
        assertSame("Expected the default number to be returned when input is null", defaultNumber, resultWhenNull);

        // 2. When the object is a Number, it should be returned unchanged
        Integer intValue = Integer.valueOf(5);
        Number resultInt = ArgumentHelper.getNumberWithDefault(intValue, defaultNumber);
        assertEquals("Expected the Integer value to be returned unchanged", intValue, resultInt);

        Double doubleValue = Double.valueOf(3.14);
        Number resultDouble = ArgumentHelper.getNumberWithDefault(doubleValue, defaultNumber);
        assertEquals("Expected the Double value to be returned unchanged", doubleValue, resultDouble);

        // 3. When the object is not a Number, a ClassCastException should be thrown
        String notANumber = "not a number";
        try {
            ArgumentHelper.getNumberWithDefault(notANumber, defaultNumber);
            fail("Expected ClassCastException when input is not a Number");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
