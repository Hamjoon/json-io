package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#floatPointDouble()}.
 */
public class ReadOptionsBuilder_floatPointDouble_22_SBDTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the internal decimal type must be DOUBLE
        // Try to use a public accessor first; if it does not exist, fall back to reflection.
        Object decimalType;
        try {
            // Many versions expose a getter; use it if present.
            decimalType = options.getClass()
                                 .getMethod("getDecimalType")
                                 .invoke(options);
        } catch (NoSuchMethodException e) {
            // No getter – access the private field directly.
            Field field = options.getClass().getDeclaredField("decimalType");
            field.setAccessible(true);
            decimalType = field.get(options);
        }

        // The expected enum constant
        Object expected = ReadOptions.Decimals.DOUBLE;

        assertEquals("floatPointDouble() should set decimal type to DOUBLE", expected, decimalType);
    }
}
