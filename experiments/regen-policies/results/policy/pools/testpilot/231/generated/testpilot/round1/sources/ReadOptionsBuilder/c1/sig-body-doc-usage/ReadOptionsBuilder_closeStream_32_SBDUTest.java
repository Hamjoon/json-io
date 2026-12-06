package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test default behavior (should be true)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build(); // build returns a ReadOptions instance
        Field closeStreamField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean defaultCloseStream = (Boolean) closeStreamField.get(defaultOptions);
        assertTrue("Default closeStream should be true", defaultCloseStream);

        // Test explicit false setting
        ReadOptionsBuilder falseBuilder = new ReadOptionsBuilder();
        falseBuilder.closeStream(false);
        Object falseOptions = falseBuilder.build();
        Field closeStreamFieldFalse = falseOptions.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        boolean falseCloseStream = (Boolean) closeStreamFieldFalse.get(falseOptions);
        assertFalse("closeStream should be false after setting to false", falseCloseStream);
    }
}
