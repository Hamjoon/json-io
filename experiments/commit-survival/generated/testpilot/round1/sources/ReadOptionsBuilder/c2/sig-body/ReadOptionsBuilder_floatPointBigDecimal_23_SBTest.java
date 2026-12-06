package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // The decimalType field is package‑private in ReadOptions; we can access it directly here
        assertEquals("Decimal type should be set to BIG_DECIMAL",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.decimalType);
    }
}
