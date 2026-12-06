package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_14_SBTest {

    @Test
    public void testShortMetaKeys() {
        // Create a fresh builder and build the default options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = builder.build();

        // Verify the default value of shortMetaKeys (expected false)
        // Use the public accessor instead of reflection to avoid ClassCastException
        assertFalse("Default shortMetaKeys should be false", defaultOptions.isShortMetaKeys());

        // Enable shortMetaKeys via the builder
        WriteOptions shortMetaOptions = builder.shortMetaKeys(true).build();

        // Verify that the flag is now true
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)",
                shortMetaOptions.isShortMetaKeys());
    }
}
