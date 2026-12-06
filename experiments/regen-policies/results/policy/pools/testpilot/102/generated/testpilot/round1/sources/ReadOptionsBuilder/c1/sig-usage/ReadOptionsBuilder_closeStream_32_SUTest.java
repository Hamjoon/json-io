package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SUTest {

    @Test
    public void testCloseStream() {
        // Test that setting closeStream to true is reflected in the built ReadOptions
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.closeStream(true).build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Test that setting closeStream to false is reflected in the built ReadOptions
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.closeStream(false).build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
