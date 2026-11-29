package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code floatPointDouble()} method of {@link ReadOptionsBuilder}.
 * The method should configure the builder so that floating‑point numbers are
 * deserialized as {@code double} values (i.e. the internal {@code decimalType}
 * is set to {@code ReadOptions.Decimals.DOUBLE}).
 */
public class ReadOptionsBuilder_floatPointDouble_22_SBDTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test
        builder.floatPointDouble();

        // Assert – the private field 'options.decimalType' must be DOUBLE
        // 1. Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // 2. Access the private 'decimalType' field inside the options object
        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);
        assertNotNull("The decimalType field should not be null", decimalValue);

        // 3. Verify that the enum constant's name is "DOUBLE"
        assertEquals("floatPointDouble() should set decimalType to DOUBLE",
                     "DOUBLE", decimalValue.toString());
    }
}
