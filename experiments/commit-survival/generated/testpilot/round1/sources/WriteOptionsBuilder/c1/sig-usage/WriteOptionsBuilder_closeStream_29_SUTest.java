package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SUTest {

    @Test
    public void testCloseStream() {
        // When closeStream is set to true the built WriteOptions must reflect that
        WriteOptions optTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream(true) should result in options.isCloseStream() == true",
                optTrue.isCloseStream());

        // When closeStream is set to false the built WriteOptions must reflect that
        WriteOptions optFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream(false) should result in options.isCloseStream() == false",
                optFalse.isCloseStream());
    }
}
