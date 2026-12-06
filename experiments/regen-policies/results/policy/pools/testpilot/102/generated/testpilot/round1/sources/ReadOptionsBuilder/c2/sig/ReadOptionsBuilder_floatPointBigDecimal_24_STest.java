package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBigDecimal_24_STest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Build options without enabling the flag – it should be false by default
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();

        Field flagField = defaultOptions.getClass().getDeclaredField("floatPointBigDecimal");
        flagField.setAccessible(true);
        assertEquals("Default floatPointBigDecimal should be false", Boolean.FALSE, flagField.get(defaultOptions));

        // Enable the flag via the builder method and verify it is true
        ReadOptionsBuilder enabledBuilder = new ReadOptionsBuilder();
        Object enabledOptions = enabledBuilder.floatPointBigDecimal().build();

        Field enabledFlagField = enabledOptions.getClass().getDeclaredField("floatPointBigDecimal");
        enabledFlagField.setAccessible(true);
        assertEquals("floatPointBigDecimal should be true after calling the builder method",
                     Boolean.TRUE, enabledFlagField.get(enabledOptions));
    }
}
