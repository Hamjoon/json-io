package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_STest {

    @Test
    public void testCloseStream() {
        // When closeStream is set to true the built WriteOptions must reflect that
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.closeStream(true).build();
        assertTrue("closeStream(true) should result in options.isCloseStream() == true",
                optionsTrue.isCloseStream());

        // When closeStream is set to false the built WriteOptions must reflect that
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.closeStream(false).build();
        assertFalse("closeStream(false) should result in options.isCloseStream() == false",
                optionsFalse.isCloseStream());
    }
}
