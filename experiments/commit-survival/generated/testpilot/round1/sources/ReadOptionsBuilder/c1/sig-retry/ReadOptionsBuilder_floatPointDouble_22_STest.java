package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_STest {

    /**
     * Retrieves the value of the {@code floatPointDouble} flag from a {@link ReadOptions}
     * instance using reflection. This approach works regardless of the exact accessor
     * method name (or lack thereof) provided by the library version under test.
     *
     * @param options the {@code ReadOptions} instance
     * @return the current value of the {@code floatPointDouble} flag
     */
    private static boolean getFloatPointDoubleFlag(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("floatPointDouble");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, try a common getter name.
            try {
                return (Boolean) ReadOptions.class
                        .getMethod("isFloatPointDouble")
                        .invoke(options);
            } catch (Exception ignored) {
                // fall through
            }
            throw new AssertionError("Unable to determine the state of floatPointDouble flag", e);
        } catch (Exception e) {
            throw new AssertionError("Failed to access floatPointDouble flag via reflection", e);
        }
    }

    @Test
    public void testFloatPointDouble() {
        // Verify the default behaviour (floatPointDouble flag should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default floatPointDouble should be false",
                getFloatPointDoubleFlag(defaultOptions));

        // Enable the floatPointDouble option and verify that the flag is set
        ReadOptions doubleOptions = new ReadOptionsBuilder()
                .floatPointDouble()   // enable the option
                .build();
        assertTrue("After calling floatPointDouble() the flag must be true",
                getFloatPointDoubleFlag(doubleOptions));
    }
}
