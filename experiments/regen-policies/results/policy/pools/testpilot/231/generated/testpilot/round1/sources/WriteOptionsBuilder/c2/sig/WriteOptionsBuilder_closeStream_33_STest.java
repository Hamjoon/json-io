package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_STest {

    @Test
    public void testCloseStream() {
        // Verify that the method returns the same builder instance (fluent API)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance for chaining", builder, returned);

        // Verify that the flag is correctly stored when set to true
        WriteOptions optsTrue = builder.build();
        assertTrue("WriteOptions should have closeStream == true after calling closeStream(true)", optsTrue.isCloseStream());

        // Verify that the flag is correctly stored when set to false
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.closeStream(false);
        WriteOptions optsFalse = builder2.build();
        assertFalse("WriteOptions should have closeStream == false after calling closeStream(false)", optsFalse.isCloseStream());
    }
}
