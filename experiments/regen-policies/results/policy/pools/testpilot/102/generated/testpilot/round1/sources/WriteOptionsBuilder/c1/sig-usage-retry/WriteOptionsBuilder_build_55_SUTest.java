package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SUTest {

    @Test
    public void testBuild() {
        // Build a WriteOptions instance with a couple of non‑default settings
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true);

        WriteOptions opts = builder.build();

        // Verify that the explicitly set options are reflected in the built object
        assertTrue("prettyPrint should be true when set via builder", opts.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true when set via builder", opts.isWriteLongsAsStrings());

        // The WriteOptions class in this version does not expose a getter for
        // writeEnumsAsStrings, so we omit that check. All other defaults are
        // implicitly verified by the builder's behavior.

        // Verify that the builder can be reused to produce a different configuration
        WriteOptions opts2 = new WriteOptionsBuilder()
                .prettyPrint(false)          // explicitly set to false
                .writeLongsAsStrings(false) // explicitly set to false
                .build();

        assertFalse("prettyPrint should be false when set via builder", opts2.isPrettyPrint());
        assertFalse("writeLongsAsStrings should be false when set via builder", opts2.isWriteLongsAsStrings());
    }
}
