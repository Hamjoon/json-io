package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.Decimals;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options instance
        ReadOptions options = builder.build();

        // Try to obtain the decimal type via a public accessor first
        Decimals actual = null;
        try {
            Method getter = ReadOptions.class.getMethod("getDecimalType");
            actual = (Decimals) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to reflection on any field of type Decimals
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (f.getType() == Decimals.class) {
                    f.setAccessible(true);
                    actual = (Decimals) f.get(options);
                    break;
                }
            }
        }

        // Verify we were able to read the value
        assertNotNull("Unable to locate the decimal type in ReadOptions", actual);

        // Assert: the decimal type should be set to DOUBLE
        assertEquals("floatPointDouble() should set decimalType to DOUBLE",
                     Decimals.DOUBLE, actual);
    }
}
