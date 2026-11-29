package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeBigInteger()} correctly configures the
 * {@link ReadOptions} to use {@link ReadOptions.Integers#BOTH} for integer handling.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_26_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer types
        builder.integerTypeBigInteger();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal integerType field must be set to BOTH
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to read the (possibly package‑private) integerType field
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        // Verify that the value matches the expected enum constant
        assertEquals("integerType should be set to BOTH",
                ReadOptions.Integers.BOTH,
                integerTypeValue);
    }
}
