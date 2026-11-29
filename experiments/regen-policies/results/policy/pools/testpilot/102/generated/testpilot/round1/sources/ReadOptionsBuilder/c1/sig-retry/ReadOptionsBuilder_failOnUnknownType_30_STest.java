package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_STest {

    @Test
    public void testFailOnUnknownType() {
        // Create a fresh builder and verify the default behaviour (should be true)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertTrue("Default failOnUnknownType should be true", defaultOptions.isFailOnUnknownType());

        // Enable the flag and verify the built options reflect the change (still true)
        builder.failOnUnknownType(true);
        ReadOptions enabledOptions = builder.build();
        assertTrue("failOnUnknownType should be true after enabling", enabledOptions.isFailOnUnknownType());

        // Disable the flag again and verify
        builder.failOnUnknownType(false);
        ReadOptions disabledOptions = builder.build();
        assertFalse("failOnUnknownType should be false after disabling", disabledOptions.isFailOnUnknownType());

        // Verify that the method returns the same builder instance for fluent chaining
        ReadOptionsBuilder returnedBuilder = builder.failOnUnknownType(true);
        assertSame("failOnUnknownType should return the same builder instance", builder, returnedBuilder);
    }
}
