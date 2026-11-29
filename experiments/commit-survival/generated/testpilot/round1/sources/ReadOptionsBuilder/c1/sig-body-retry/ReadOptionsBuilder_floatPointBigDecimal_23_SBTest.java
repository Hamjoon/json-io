package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SBTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Build the options before calling the method to ensure the default is not BIG_DECIMAL
        ReadOptions before = builder.build();

        // The default may be DOUBLE or FLOAT; we only care that it changes after the call
        assertNotEquals(ReadOptions.Decimals.BIG_DECIMAL, before.getDecimalType());

        // Invoke the method under test and build the resulting options
        ReadOptions after = builder.floatPointBigDecimal().build();

        // Verify that the decimal type has been set to BIG_DECIMAL
        assertEquals(ReadOptions.Decimals.BIG_DECIMAL, after.getDecimalType());
    }
}
