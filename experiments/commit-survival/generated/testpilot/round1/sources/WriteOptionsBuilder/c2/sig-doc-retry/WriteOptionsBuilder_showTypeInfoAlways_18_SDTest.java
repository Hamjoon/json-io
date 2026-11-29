package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_SDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Invoke the method under test
        builder.showTypeInfoAlways();

        // Build the immutable WriteOptions object
        WriteOptions options = builder.build();

        // Verify that the builder enabled both the generic type‑info flag
        // and the “always” variant.  The WriteOptions API exposes these as
        // boolean getters without the “is” prefix.
        assertTrue("showTypeInfo should be enabled", options.showTypeInfo());
        assertTrue("showTypeInfoAlways should be enabled", options.showTypeInfoAlways());
    }
}
