package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and build the options object
        ReadOptions options = builder.floatPointDouble().build();

        // Assert – the internal decimal type must be DOUBLE.
        // The ReadOptions class does not expose a public getter for the enum,
        // so we use reflection to verify the value.
        try {
            java.lang.reflect.Field field = options.getClass().getDeclaredField("decimalType");
            field.setAccessible(true);
            Object enumValue = field.get(options);
            assertNotNull("decimalType field should not be null", enumValue);
            // The enum type is ReadOptions.Decimals; compare its name.
            assertEquals("DOUBLE", enumValue.toString());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access decimalType field via reflection: " + e);
        }
    }
}
