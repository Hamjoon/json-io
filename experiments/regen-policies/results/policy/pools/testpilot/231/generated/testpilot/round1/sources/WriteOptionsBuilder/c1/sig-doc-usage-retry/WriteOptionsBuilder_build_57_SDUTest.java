package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SDUTest {

    @Test
    public void testBuild() {
        // Build a WriteOptions instance using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // The returned object must not be null and must be of the expected type
        assertNotNull("build() returned null", options);
        assertTrue("Returned object is not a WriteOptions", options instanceof WriteOptions);

        // WriteOptions is sealed after build – verify via the public isSealed() method
        // (the class does not expose a 'sealed' field directly)
        assertTrue("WriteOptions should be sealed after build()", options.isSealed());
    }
}
