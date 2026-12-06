package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_33_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify the default value (should be true)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();
        Field closeStreamField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("Default closeStream should be true", (Boolean) closeStreamField.get(defaultOptions));

        // 2. Set closeStream to false and verify the change is reflected
        WriteOptionsBuilder customBuilder = new WriteOptionsBuilder();
        customBuilder.closeStream(false);
        Object customOptions = customBuilder.build();
        Field customCloseStreamField = customOptions.getClass().getDeclaredField("closeStream");
        customCloseStreamField.setAccessible(true);
        assertFalse("closeStream should be false after calling closeStream(false)", (Boolean) customCloseStreamField.get(customOptions));
    }
}
