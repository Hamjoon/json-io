package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable the float‑point‑double option
        builder.floatPointDouble();

        // Use reflection to obtain the internal ReadOptions instance that the builder holds
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", optionsObj);
        assertTrue("ReadOptions instance should be of type ReadOptions",
                optionsObj instanceof ReadOptions);

        // Retrieve the decimal type from the ReadOptions instance via its private field
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalType = decimalField.get(optionsObj);

        // Assert – the decimal type must be DOUBLE after calling floatPointDouble()
        assertEquals("Decimal type should be DOUBLE after invoking floatPointDouble()",
                ReadOptions.Decimals.DOUBLE, decimalType);
    }
}
