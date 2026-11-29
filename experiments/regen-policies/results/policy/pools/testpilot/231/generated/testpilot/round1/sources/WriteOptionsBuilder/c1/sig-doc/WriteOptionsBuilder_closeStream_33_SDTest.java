package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SDTest {

    @Test
    public void testCloseStream() {
        // 1. Verify the default value (should be true)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertTrue("The default closeStream flag should be true", defaultOptions.isCloseStream());

        // 2. Set closeStream to false and verify the builder returns itself (fluent API)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.closeStream(false);
        assertSame("closeStream should return the same builder instance for chaining", builder, returned);

        WriteOptions optsFalse = builder.build();
        assertFalse("closeStream set to false should be reflected in the built options", optsFalse.isCloseStream());

        // 3. Change back to true and verify the change is applied
        builder.closeStream(true);
        WriteOptions optsTrue = builder.build();
        assertTrue("closeStream set back to true should be reflected in the built options", optsTrue.isCloseStream());
    }
}
