package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SBDTest {

    @Test
    public void testFailOnUnknownType() {
        // Create a fresh builder and verify the default value (should be false)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("Default failOnUnknownType should be false", defaultOptions.isFailOnUnknownType());

        // Enable the flag and verify it is reflected in the built options
        builder.failOnUnknownType(true);
        ReadOptions enabledOptions = builder.build();
        assertTrue("failOnUnknownType should be true after enabling", enabledOptions.isFailOnUnknownType());

        // Disable the flag again and verify the change
        builder.failOnUnknownType(false);
        ReadOptions disabledOptions = builder.build();
        assertFalse("failOnUnknownType should be false after disabling", disabledOptions.isFailOnUnknownType());
    }
}
