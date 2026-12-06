package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Build options with the flag set to true
        WriteOptions options = WriteOptionsBuilder.builder()
                .allowNanAndInfinity(true)
                .build();

        // Verify that the flag is correctly stored in the resulting WriteOptions instance
        assertTrue("allowNanAndInfinity should be true when set via the builder", options.isAllowNanAndInfinity());

        // Also verify that the default (when not set) is false – this guards against accidental
        // side‑effects from other builder methods.
        WriteOptions defaultOptions = WriteOptionsBuilder.builder().build();
        assertFalse("allowNanAndInfinity should be false by default", defaultOptions.isAllowNanAndInfinity());
    }
}
