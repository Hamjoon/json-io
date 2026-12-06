package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_STest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Build default options – the flag should be false
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();

        Field flagField = defaultOptions.getClass().getDeclaredField("floatPointDouble");
        flagField.setAccessible(true);
        assertFalse("floatPointDouble should be false by default", (Boolean) flagField.get(defaultOptions));

        // Enable the float‑point‑as‑double option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.floatPointDouble();               // the method under test
        Object options = builder.build();

        // Verify that the flag is now true
        Field flagFieldAfter = options.getClass().getDeclaredField("floatPointDouble");
        flagFieldAfter.setAccessible(true);
        assertTrue("floatPointDouble should be true after calling floatPointDouble()", 
                   (Boolean) flagFieldAfter.get(options));
    }
}
