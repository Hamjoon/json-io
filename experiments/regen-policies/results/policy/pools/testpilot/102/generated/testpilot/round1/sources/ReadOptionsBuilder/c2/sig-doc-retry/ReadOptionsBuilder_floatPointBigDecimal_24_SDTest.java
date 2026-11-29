package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SDTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // default builder – the flag should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("floatPointBigDecimal flag should be false by default",
                getFloatPointBigDecimalFlag(defaultOptions));

        // enable the flag via the builder method
        ReadOptions bigDecimalOptions = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        assertTrue("floatPointBigDecimal flag should be true after calling floatPointBigDecimal()",
                getFloatPointBigDecimalFlag(bigDecimalOptions));
    }

    /**
     * Retrieves the value of the {@code floatPointBigDecimal} flag from a {@link ReadOptions}
     * instance. The implementation first tries to call a public accessor method (either
     * {@code isFloatPointBigDecimal()} or {@code getFloatPointBigDecimal()}). If neither method
     * exists, it falls back to reflective field access.
     *
     * @param options the {@link ReadOptions} instance to inspect
     * @return the current value of the {@code floatPointBigDecimal} flag
     * @throws Exception if reflection fails
     */
    private static boolean getFloatPointBigDecimalFlag(ReadOptions options) throws Exception {
        // Try the conventional boolean getter first
        try {
            Method m = options.getClass().getMethod("isFloatPointBigDecimal");
            return (boolean) m.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to next attempt
        }

        // Some libraries expose a "get" style accessor
        try {
            Method m = options.getClass().getMethod("getFloatPointBigDecimal");
            return (boolean) m.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to field access
        }

        // Fallback: direct field access (may be private)
        Field f = options.getClass().getDeclaredField("floatPointBigDecimal");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }
}
