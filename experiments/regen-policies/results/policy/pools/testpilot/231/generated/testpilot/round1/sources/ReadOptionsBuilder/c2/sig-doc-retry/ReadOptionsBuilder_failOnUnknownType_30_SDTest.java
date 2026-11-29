package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // By default the flag should be true (the library's default behavior)
        ReadOptions defaultOptions = builder.build();
        assertTrue("Default should fail on unknown type", defaultOptions.isFailOnUnknownType());

        // Enable the flag explicitly and verify it is reflected in the built options
        builder.failOnUnknownType(true);
        ReadOptions enabledOptions = builder.build();
        assertTrue("Should fail on unknown type when enabled", enabledOptions.isFailOnUnknownType());

        // Disable the flag and verify it is reflected
        builder.failOnUnknownType(false);
        ReadOptions disabledOptions = builder.build();
        assertFalse("Should not fail on unknown type when disabled", disabledOptions.isFailOnUnknownType());
    }
}
