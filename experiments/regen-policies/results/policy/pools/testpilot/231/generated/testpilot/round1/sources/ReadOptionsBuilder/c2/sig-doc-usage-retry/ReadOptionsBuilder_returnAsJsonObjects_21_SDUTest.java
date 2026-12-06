package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build options with the returnAsJsonObjects flag enabled
        ReadOptions opts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        assertTrue("returnAsJsonObjects should be true after calling the builder method",
                opts.isReturnAsJsonObjects());

        // Build options without calling returnAsJsonObjects to ensure default is false
        ReadOptions defaultOpts = new ReadOptionsBuilder()
                .build();

        // Verify that the default flag is false
        assertFalse("returnAsJsonObjects should be false by default",
                defaultOpts.isReturnAsJsonObjects());
    }
}
