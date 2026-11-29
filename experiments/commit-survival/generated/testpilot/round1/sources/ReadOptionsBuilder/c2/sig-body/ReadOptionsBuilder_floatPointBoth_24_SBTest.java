package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBoth_24_SBTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable both‑point handling
        builder.floatPointBoth();

        // Assert: the private ReadOptions instance inside the builder has its
        // decimalType field set to ReadOptions.Decimals.BOTH
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("ReadOptions instance should exist", options);

        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);
        assertNotNull("decimalType should be set", decimalValue);

        // Resolve the enum constant BOTH from ReadOptions.Decimals
        Class<?> decimalsEnum = Class.forName("com.cedarsoftware.io.ReadOptions$Decimals");
        Object both = Enum.valueOf((Class<Enum>) decimalsEnum, "BOTH");

        assertEquals("floatPointBoth() must set decimalType to BOTH", both, decimalValue);
    }
}
