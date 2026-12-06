package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the default (the library defaults to failing on unknown types)
        ReadOptions defaultOptions = builder.build();
        assertTrue("Default failOnUnknownType should be true", defaultOptions.isFailOnUnknownType());

        // Enable failing on unknown types and verify (should stay true)
        builder.failOnUnknownType(true);
        ReadOptions failEnabled = builder.build();
        assertTrue("failOnUnknownType(true) should enable the flag", failEnabled.isFailOnUnknownType());

        // Disable it again and verify
        builder.failOnUnknownType(false);
        ReadOptions failDisabled = builder.build();
        assertFalse("failOnUnknownType(false) should disable the flag", failDisabled.isFailOnUnknownType());
    }
}
