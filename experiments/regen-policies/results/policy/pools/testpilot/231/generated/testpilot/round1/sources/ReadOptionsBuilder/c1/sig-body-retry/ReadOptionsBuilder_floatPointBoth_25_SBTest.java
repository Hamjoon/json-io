package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.floatPointBoth();

        // Assert: the method should return the same builder (fluent API)
        assertSame("floatPointBoth should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the decimal type is set to BOTH
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Decimal type should be set to BOTH",
                ReadOptions.Decimals.BOTH,
                options.getDecimalType());
    }
}
