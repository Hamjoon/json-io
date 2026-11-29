package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Build options with the flag set to true
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .allowNanAndInfinity(true);
        WriteOptions options = builder.build();

        // Verify that the flag is correctly stored in the resulting WriteOptions instance
        assertTrue("allowNanAndInfinity should be true when set via the builder", options.isAllowNanAndInfinity());

        // Also verify that the default (when not set) is false – this guards against accidental
        // side‑effects from other builder methods.
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("allowNanAndInfinity should be false by default", defaultOptions.isAllowNanAndInfinity());
    }
}
