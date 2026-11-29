package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code floatPointBoth()} method of {@link ReadOptionsBuilder}.
 * The method should set the {@code decimalType} field of the built {@link ReadOptions}
 * to {@link ReadOptions.Decimals#BOTH}.
 */
public class ReadOptionsBuilder_floatPointBoth_25_SBTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointBoth();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to read the private 'decimalType' field
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);

        // Assert: the field should be set to ReadOptions.Decimals.BOTH
        assertNotNull("decimalType should not be null", decimalValue);
        assertEquals("decimalType should be BOTH",
                ReadOptions.Decimals.BOTH,
                decimalValue);
    }
}
