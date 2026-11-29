package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeBigInteger()} correctly configures the
 * {@link ReadOptions} to use {@link ReadOptions.Integers#BOTH} for integer handling.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_26_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer types
        builder.integerTypeBigInteger();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the options instance must not be null
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the integer handling mode is BOTH (i.e., Long or BigInteger)
        assertEquals("integerType should be set to BOTH",
                ReadOptions.Integers.BOTH,
                options.getIntegerType());
    }
}
