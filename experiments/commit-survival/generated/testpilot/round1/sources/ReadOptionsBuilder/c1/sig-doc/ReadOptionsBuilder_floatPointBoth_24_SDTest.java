package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#floatPointBoth()} configures the resulting {@code ReadOptions}
 * to enable both double and {@code BigDecimal} handling for floating‑point numbers.
 */
public class ReadOptionsBuilder_floatPointBoth_24_SDTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Build a ReadOptions instance with the floatPointBoth() configuration.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object readOptions = builder.floatPointBoth().build();

        // Use reflection to verify the internal flags are both true.
        Class<?> roClass = readOptions.getClass();

        Field doubleField = roClass.getDeclaredField("floatPointDouble");
        doubleField.setAccessible(true);
        boolean doubleEnabled = (boolean) doubleField.get(readOptions);

        Field bigDecimalField = roClass.getDeclaredField("floatPointBigDecimal");
        bigDecimalField.setAccessible(true);
        boolean bigDecimalEnabled = (boolean) bigDecimalField.get(readOptions);

        assertTrue("floatPointDouble should be enabled by floatPointBoth()", doubleEnabled);
        assertTrue("floatPointBigDecimal should be enabled by floatPointBoth()", bigDecimalEnabled);
    }
}
