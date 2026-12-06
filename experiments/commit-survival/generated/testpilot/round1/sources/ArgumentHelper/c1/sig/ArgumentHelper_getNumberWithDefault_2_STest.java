package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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

        // 3. Numeric strings should be parsed to a Number
        Number fromIntString = ArgumentHelper.getNumberWithDefault("123", defaultNumber);
        assertThat(fromIntString, instanceOf(Number.class));
        assertEquals(123L, fromIntString.longValue());

        Number fromDecimalString = ArgumentHelper.getNumberWithDefault("45.6", defaultNumber);
        assertThat(fromDecimalString, instanceOf(Number.class));
        assertEquals(45.6, fromDecimalString.doubleValue(), 0.0001);

        // 4. Non‑numeric strings should fall back to the default
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault("abc", defaultNumber));

        // 5. Objects that are not Numbers nor parsable strings should also return the default
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault(Boolean.TRUE, defaultNumber));
        assertEquals(defaultNumber, ArgumentHelper.getNumberWithDefault(new Object(), defaultNumber));
    }
}
