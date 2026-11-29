package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_29_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // default builder – closeStream should be true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();

        Field closeStreamField = WriteOptions.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean defaultCloseStream = (Boolean) closeStreamField.get(defaultOptions);
        assertTrue("Default closeStream should be true", defaultCloseStream);

        // explicitly set closeStream to false and verify the built options reflect that
        WriteOptionsBuilder customBuilder = new WriteOptionsBuilder();
        customBuilder.closeStream(false);
        WriteOptions customOptions = customBuilder.build();

        boolean customCloseStream = (Boolean) closeStreamField.get(customOptions);
        assertFalse("closeStream should be false after calling closeStream(false)", customCloseStream);
    }
}
