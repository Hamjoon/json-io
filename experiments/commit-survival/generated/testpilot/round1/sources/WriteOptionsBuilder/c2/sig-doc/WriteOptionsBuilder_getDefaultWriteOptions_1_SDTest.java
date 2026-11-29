package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions via the static method.
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", defaultOpts);

        // The method should return the same instance on each call (singleton semantics).
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Subsequent calls must return the same instance", defaultOpts, secondCall);

        // A freshly built WriteOptions (using the builder with no customisation) must be equal
        // to the default instance. This verifies that the default instance reflects the builder's
        // default configuration.
        WriteOptions builtDefault = WriteOptionsBuilder.builder().build();
        assertEquals("Builder‑produced default options must equal the static default instance",
                     defaultOpts, builtDefault);
    }
}
