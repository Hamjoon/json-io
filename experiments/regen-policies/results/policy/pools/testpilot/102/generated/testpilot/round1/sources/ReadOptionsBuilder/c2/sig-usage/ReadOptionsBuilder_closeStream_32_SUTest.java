package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SUTest {

    @Test
    public void testCloseStream() {
        // Test that closeStream(true) results in a ReadOptions with closeStream enabled
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.closeStream(true).build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Test that closeStream(false) results in a ReadOptions with closeStream disabled
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.closeStream(false).build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
