package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Create a fresh builder and verify the default state (should be false)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default, returnAsJsonObjects should be false",
                defaultOptions.isReturnJsonObjects());

        // Enable the returnAsJsonObjects flag
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Verify that the flag is now true
        assertTrue("After calling returnAsJsonObjects(), the flag should be true",
                options.isReturnJsonObjects());
    }
}
