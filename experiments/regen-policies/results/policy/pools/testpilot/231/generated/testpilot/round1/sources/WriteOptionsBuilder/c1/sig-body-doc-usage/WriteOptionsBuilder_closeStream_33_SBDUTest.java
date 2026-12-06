package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#closeStream(boolean)} method.
 */
public class WriteOptionsBuilder_closeStream_33_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Default behaviour – closeStream should be true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // Explicitly set closeStream to false
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        // Use reflection to read the private 'closeStream' field from WriteOptions
        Field closeStreamField = WriteOptions.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        boolean defaultClose = (boolean) closeStreamField.get(defaultOptions);
        boolean falseClose = (boolean) closeStreamField.get(falseOptions);

        assertTrue("Default closeStream should be true", defaultClose);
        assertFalse("closeStream set to false should be reflected in the built options", falseClose);
    }
}
