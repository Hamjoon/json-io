package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SBDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Build a ReadOptions instance with the floatPointBigDecimal flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // Use the public accessor to obtain the configured decimal type
        ReadOptions.Decimals decimalValue = options.getDecimalType();

        // Verify that the decimal type is set to BIG_DECIMAL
        assertEquals(
                "Decimal type should be BIG_DECIMAL when floatPointBigDecimal() is used",
                ReadOptions.Decimals.BIG_DECIMAL,
                decimalValue
        );
    }
}
