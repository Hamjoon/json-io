package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // default builder – should have closeStream = true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        Object defaultOptions = defaultBuilder.build(); // returns WriteOptions
        Field closeStreamField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("Default closeStream should be true", (Boolean) closeStreamField.get(defaultOptions));

        // builder with closeStream set to false
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.closeStream(false);
        Object options = builder.build();
        Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        assertFalse("closeStream should be false after calling closeStream(false)", (Boolean) field.get(options));

        // builder with closeStream set back to true
        builder.closeStream(true);
        Object optionsTrue = builder.build();
        Field fieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        fieldTrue.setAccessible(true);
        assertTrue("closeStream should be true after calling closeStream(true)", (Boolean) fieldTrue.get(optionsTrue));
    }
}
