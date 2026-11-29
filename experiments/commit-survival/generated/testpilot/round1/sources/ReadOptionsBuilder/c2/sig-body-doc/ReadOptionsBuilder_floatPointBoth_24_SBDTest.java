package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SBDTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointBoth();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", optionsObj);
        assertTrue("options field should be of type ReadOptions", optionsObj instanceof ReadOptions);
        ReadOptions options = (ReadOptions) optionsObj;

        // Use reflection again to read the 'decimalType' enum value from ReadOptions
        Field decimalTypeField = ReadOptions.class.getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(options);

        // Assert: the decimal type must be set to BOTH
        assertEquals("floatPointBoth() should set decimalType to BOTH",
                ReadOptions.Decimals.BOTH, decimalTypeValue);
    }
}
