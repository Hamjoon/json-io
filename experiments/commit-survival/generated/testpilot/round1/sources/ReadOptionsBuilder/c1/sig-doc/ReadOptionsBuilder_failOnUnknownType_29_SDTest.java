package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (for chaining)
        ReadOptionsBuilder returned = builder.failOnUnknownType(true);
        assertSame("failOnUnknownType should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and verify the flag is set to true
        ReadOptions options = builder.build();
        assertTrue("ReadOptions should have failOnUnknownType set to true", options.isFailOnUnknownType());

        // Reset the flag to false and verify the change is reflected
        builder.failOnUnknownType(false);
        ReadOptions optionsAfterReset = builder.build();
        assertFalse("ReadOptions should have failOnUnknownType set to false after reset", optionsAfterReset.isFailOnUnknownType());
    }
}
