package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SBDUTest {

    @Test
    public void testCloseStream() {
        // Verify that explicitly setting closeStream to false is respected
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());

        // Verify that the default value of closeStream is true when not overridden
        WriteOptions optionsDefault = new WriteOptionsBuilder()
                .build();
        assertTrue("closeStream should be true by default", optionsDefault.isCloseStream());
    }
}
