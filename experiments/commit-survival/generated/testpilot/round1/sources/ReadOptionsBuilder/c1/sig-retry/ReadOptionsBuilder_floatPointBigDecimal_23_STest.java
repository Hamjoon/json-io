package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_STest {

    private static boolean getFloatPointBigDecimalFlag(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("floatPointBigDecimal");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access floatPointBigDecimal flag via reflection: " + e);
            return false; // unreachable, but required for compilation
        }
    }

    @Test
    public void testFloatPointBigDecimal() {
        // Verify the default behaviour (big‑decimal conversion disabled)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default floatPointBigDecimal should be false",
                getFloatPointBigDecimalFlag(defaultOptions));

        // Enable the option via the builder method and verify the resulting ReadOptions
        ReadOptions enabledOptions = builder.floatPointBigDecimal().build();
        assertTrue("After calling floatPointBigDecimal() the option should be true",
                getFloatPointBigDecimalFlag(enabledOptions));
    }
}
