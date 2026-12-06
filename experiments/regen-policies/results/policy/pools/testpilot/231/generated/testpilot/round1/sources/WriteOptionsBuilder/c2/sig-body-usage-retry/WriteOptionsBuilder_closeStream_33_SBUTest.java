package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SBUTest {

    @Test
    public void testCloseStream() {
        // When closeStream is set to true the built WriteOptions must reflect that
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.closeStream(true).build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // When closeStream is set to false the built WriteOptions must reflect that
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.closeStream(false).build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
