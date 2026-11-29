package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_32_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // default behavior – should be true
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();
        Field closeField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeField.setAccessible(true);
        assertTrue("Default closeStream should be true", (Boolean) closeField.get(defaultOptions));

        // explicit false – should be reflected in the built options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.closeStream(false);
        Object options = builder.build();
        Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        assertFalse("closeStream should be false after calling closeStream(false)", (Boolean) field.get(options));
    }
}
