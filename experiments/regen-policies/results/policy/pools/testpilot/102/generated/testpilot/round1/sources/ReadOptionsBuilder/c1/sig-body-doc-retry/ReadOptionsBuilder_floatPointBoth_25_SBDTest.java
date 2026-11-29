package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that the {@link ReadOptionsBuilder#floatPointBoth()} method correctly configures the
 * {@link ReadOptions} instance to use {@link ReadOptions.Decimals#BOTH}.
 *
 * The original test failed because {@code ReadOptions} does not expose a public
 * {@code getDecimalType()} accessor.  To keep the test robust across library versions we
 * retrieve the value via reflection.
 */
public class ReadOptionsBuilder_floatPointBoth_25_SBDTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BOTH floating‑point handling and build the options
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the decimal type should be set to BOTH
        // Use reflection to read the private field that stores the decimal type.
        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);

        assertNotNull("Decimal type field should not be null", decimalValue);
        assertEquals("Decimal type should be BOTH after calling floatPointBoth()",
                     ReadOptions.Decimals.BOTH,
                     decimalValue);
    }
}
