package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SUTest {

    @Test
    public void testCloseStream() {
        // When closeStream is set to false, the built WriteOptions must reflect false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());

        // When closeStream is set to true, the built WriteOptions must reflect true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Verify that a subsequent call overrides the previous value
        WriteOptions optionsOverride = new WriteOptionsBuilder()
                .closeStream(false)   // first set to false
                .closeStream(true)    // then override to true
                .build();
        assertTrue("closeStream should reflect the last call (true)", optionsOverride.isCloseStream());
    }
}
