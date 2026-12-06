package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build options with the flag enabled
        ReadOptions optsWithFlag = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Build options without the flag (default)
        ReadOptions optsWithoutFlag = new ReadOptionsBuilder()
                .build();

        // Use the public accessor (if present) to check the flag value.
        // The ReadOptions class exposes the flag via isReturnAsJsonObjects().
        boolean flagValueWith = optsWithFlag.isReturnAsJsonObjects();
        boolean flagValueWithout = optsWithoutFlag.isReturnAsJsonObjects();

        // Verify that the flag is true when the builder method is called
        assertTrue("returnAsJsonObjects should be true when the builder method is invoked", flagValueWith);
        // Verify that the flag is false by default
        assertFalse("returnAsJsonObjects should be false by default", flagValueWithout);
    }
}
