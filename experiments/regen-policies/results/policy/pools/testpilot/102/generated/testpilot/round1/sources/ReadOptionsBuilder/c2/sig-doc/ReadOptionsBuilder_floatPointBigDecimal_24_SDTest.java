package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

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
     * Uses reflection to read the private {@code floatPointBigDecimal} field from {@link ReadOptions}.
     */
    private static boolean getFloatPointBigDecimalFlag(ReadOptions options) throws Exception {
        Field f = ReadOptions.class.getDeclaredField("floatPointBigDecimal");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }
}
