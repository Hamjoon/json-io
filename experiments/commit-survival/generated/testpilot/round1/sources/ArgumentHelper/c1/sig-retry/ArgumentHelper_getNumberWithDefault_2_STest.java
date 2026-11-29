package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        // default value to be used when conversion is not possible
        Number defaultNumber = 99;

        // 1. null input should return the default
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault(null, defaultNumber));

        // 2. Input already a Number should be returned unchanged
        Number intInput = 7;
        assertEquals(intInput, ArgumentHelper.getNumberWithDefault(intInput, defaultNumber));

        Number doubleInput = 3.14;
        assertEquals(doubleInput, ArgumentHelper.getNumberWithDefault(doubleInput, defaultNumber));

        // 3. Strings (numeric or not) are not parsed by getNumberWithDefault and therefore fall back to the default
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault("123", defaultNumber));
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault("45.6", defaultNumber));
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault("abc", defaultNumber));

        // 4. Objects that are not Numbers nor parsable strings should also return the default
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault(Boolean.TRUE, defaultNumber));
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault(new Object(), defaultNumber));
    }
}
