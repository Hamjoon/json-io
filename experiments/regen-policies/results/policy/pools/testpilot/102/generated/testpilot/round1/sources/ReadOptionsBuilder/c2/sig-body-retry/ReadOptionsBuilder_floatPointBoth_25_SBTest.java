package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBTest {

    @Test
    public void testFloatPointBoth() {
        // Create a new builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.floatPointBoth();

        // Verify the fluent API returns the same builder instance
        assertSame("floatPointBoth should return the same builder for chaining", builder, returned);

        // Verify that the builder now holds the BOTH decimal type
        assertEquals("Decimal type should be BOTH after calling floatPointBoth()",
                ReadOptions.Decimals.BOTH, builder.getDecimalType());

        // Build the ReadOptions and verify it is not null
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
    }
}
