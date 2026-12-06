package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SBTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.floatPointBigDecimal();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("floatPointBigDecimal should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions and verify that the decimal type has been set to BIG_DECIMAL
        ReadOptions options = builder.build();

        // Use the public accessor to check the decimal type
        assertEquals("Decimal type should be set to BIG_DECIMAL",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType());
    }
}
