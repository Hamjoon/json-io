package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the BigDecimal handling for floating‑point numbers
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the resulting ReadOptions must have its decimal type set to BIG_DECIMAL
        assertNotNull("ReadOptions should not be null", options);
        assertEquals(
                "Decimal type should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType()
        );
    }
}
