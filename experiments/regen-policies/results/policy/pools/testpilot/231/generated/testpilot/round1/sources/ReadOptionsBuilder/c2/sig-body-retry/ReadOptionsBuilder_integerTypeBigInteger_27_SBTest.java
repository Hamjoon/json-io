package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link ReadOptionsBuilder#integerTypeBigInteger()} correctly configures the
 * {@link ReadOptions} instance to use {@link ReadOptions.Integers#BOTH}.
 *
 * The original test accessed a non‑existent private field named {@code integerType}.
 * The implementation of {@code ReadOptions} does not expose that field name, so the
 * test now discovers the field of type {@code ReadOptions.Integers} via reflection.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_27_SBTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeBigInteger();

        // Assert: the method returns the same builder (fluent API)
        assertSame("integerTypeBigInteger should return the same builder instance", builder, returned);

        // Build the ReadOptions instance to inspect its configuration
        ReadOptions options = builder.build();
        assertNotNull("The built ReadOptions instance should not be null", options);

        // Find the private field that holds the integer type configuration.
        // The field name may change across versions, so we locate it by type.
        Field integerTypeField = null;
        for (Field f : ReadOptions.class.getDeclaredFields()) {
            if (f.getType() == ReadOptions.Integers.class) {
                integerTypeField = f;
                break;
            }
        }
        assertNotNull("ReadOptions should contain a field of type ReadOptions.Integers", integerTypeField);
        integerTypeField.setAccessible(true);

        // Verify that the integer type has been set to BOTH
        Object integerTypeValue = integerTypeField.get(options);
        assertEquals("integerType should be set to ReadOptions.Integers.BOTH",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
