package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SBTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (fluent API)
        assertSame("integerTypeBigInteger() should return the same builder instance",
                builder, builder.integerTypeBigInteger());

        // Build the ReadOptions and verify the integer type is set to BOTH
        ReadOptions options = builder.build();

        // Use the public getter to retrieve the integer type
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                ReadOptions.Integers.BOTH, options.getIntegerType());
    }
}
