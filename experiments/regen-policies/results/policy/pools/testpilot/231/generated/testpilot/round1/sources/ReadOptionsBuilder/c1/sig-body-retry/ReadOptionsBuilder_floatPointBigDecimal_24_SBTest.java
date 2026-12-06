package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Build a ReadOptions instance with the floatPointBigDecimal() setting enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // Verify that the builder set the decimal type to BIG_DECIMAL.
        // Use the public getter instead of reflection to avoid visibility issues.
        assertEquals("decimalType should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType());
    }
}
