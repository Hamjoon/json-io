package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_STest {

    @Test
    public void testCloseStream() {
        // Verify that the builder returns itself for fluent chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance for chaining", builder, returned);

        // When closeStream is set to true, the built options must reflect that
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("WriteOptions should have closeStream == true when set to true", optsTrue.isCloseStream());

        // When closeStream is set to false, the built options must reflect that
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("WriteOptions should have closeStream == false when set to false", optsFalse.isCloseStream());
    }
}
