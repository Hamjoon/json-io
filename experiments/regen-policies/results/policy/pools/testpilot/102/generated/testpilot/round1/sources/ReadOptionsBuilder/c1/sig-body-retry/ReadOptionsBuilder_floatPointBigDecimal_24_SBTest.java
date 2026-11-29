package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BIG_DECIMAL handling for floating‑point numbers
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the decimal type should be set to BIG_DECIMAL
        assertEquals(
                "Decimal type should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType()
        );
    }
}
