package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class WriteOptionsBuilder_showTypeInfoAlways_21_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Build a WriteOptions instance with the showTypeInfoAlways flag enabled
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder
                .showTypeInfoAlways()
                .build();

        // The WriteOptions should now be configured to always include type information.
        // Verify this via the appropriate accessor on WriteOptions.
        assertTrue("showTypeInfoAlways should be enabled after calling showTypeInfoAlways()",
                options.isShowTypeInfoAlways());
    }
}
