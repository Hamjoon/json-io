package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_31_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // Default behavior – closeStream should be true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();

        Field closeStreamField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("Default closeStream should be true", (Boolean) closeStreamField.get(defaultOptions));

        // Explicitly set closeStream to false and verify
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder();
        Object falseOptions = falseBuilder.closeStream(false).build();

        // Re‑use the same Field instance (same class)
        assertFalse("closeStream should be false after calling closeStream(false)",
                (Boolean) closeStreamField.get(falseOptions));
    }
}
