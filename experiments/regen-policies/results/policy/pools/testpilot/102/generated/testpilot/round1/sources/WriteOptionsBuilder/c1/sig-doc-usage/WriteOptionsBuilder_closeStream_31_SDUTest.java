package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SDUTest {

    @Test
    public void testCloseStream() {
        // When closeStream is set to true, the built WriteOptions should reflect that.
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // When closeStream is set to false, the built WriteOptions should reflect that.
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
