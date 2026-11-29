package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal handling for floating‑point numbers and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the decimal type in the resulting ReadOptions must be BIG_DECIMAL
        assertEquals(
                "Decimal type should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType()   // use the public accessor instead of the non‑existent field
        );
    }
}
