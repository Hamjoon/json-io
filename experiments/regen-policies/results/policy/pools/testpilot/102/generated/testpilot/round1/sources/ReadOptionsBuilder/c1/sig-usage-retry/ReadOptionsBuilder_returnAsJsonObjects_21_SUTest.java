package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build options with the flag enabled
        ReadOptions enabled = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is set to true
        assertTrue("returnAsJsonObjects() should enable the flag", enabled.isReturnAsJsonObjects());

        // Build options without calling the method (default behavior)
        ReadOptions defaultOpts = new ReadOptionsBuilder()
                .build();

        // Verify that the flag defaults to false
        assertFalse("By default returnAsJsonObjects flag should be false", defaultOpts.isReturnAsJsonObjects());
    }
}
