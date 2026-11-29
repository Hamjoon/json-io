package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        // Default value to be used when the input is not a Number or is null
        Number defaultNumber = Integer.valueOf(42);

        // Case 1: input is null -> should return the default instance
        Number resultNull = ArgumentHelper.getNumberWithDefault(null, defaultNumber);
        assertSame("When input is null the default should be returned (same instance)", defaultNumber, resultNull);

        // Case 2: input is already a Number (Integer) -> should return the same Integer instance
        Integer intValue = Integer.valueOf(7);
        Number resultInt = ArgumentHelper.getNumberWithDefault(intValue, defaultNumber);
        assertSame("When input is a Number the same instance should be returned", intValue, resultInt);

        // Case 3: input is a different Number type (Long) -> should return that Long instance
        Long longValue = Long.valueOf(123L);
        Number resultLong = ArgumentHelper.getNumberWithDefault(longValue, defaultNumber);
        assertSame("When input is a Number of another type the same instance should be returned", longValue, resultLong);

        // Case 4: input is not a Number (e.g., a String) -> should fall back to the default
        String notANumber = "not a number";
        Number resultString = ArgumentHelper.getNumberWithDefault(notANumber, defaultNumber);
        assertSame("When input is not a Number the default should be returned", defaultNumber, resultString);
    }
}
