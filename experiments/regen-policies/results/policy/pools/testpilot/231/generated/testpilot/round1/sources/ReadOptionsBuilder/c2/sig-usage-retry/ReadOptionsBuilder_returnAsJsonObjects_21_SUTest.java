package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build default options – the flag should be false
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();

        // Build options with returnAsJsonObjects() – the flag should be true
        ReadOptions jsonOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Use the public accessor (if present) to verify the flag.
        // The accessor follows the JavaBean convention for a boolean property:
        //   isReturnJsonObjects()
        // If the method does not exist, the test will fail at compile time,
        // making the problem obvious.
        assertFalse("Default options should not return JSON objects", defaultOpts.isReturnJsonObjects());
        assertTrue("Builder should enable returning JSON objects", jsonOpts.isReturnJsonObjects());
    }
}
