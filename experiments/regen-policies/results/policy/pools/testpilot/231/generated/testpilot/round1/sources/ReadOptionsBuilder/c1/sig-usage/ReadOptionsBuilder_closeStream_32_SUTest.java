package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SUTest {

    @Test
    public void testCloseStream() {
        // Test that the builder correctly propagates the closeStream flag when set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder().closeStream(true);
        ReadOptions optionsTrue = builderTrue.build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Test that the builder correctly propagates the closeStream flag when set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder().closeStream(false);
        ReadOptions optionsFalse = builderFalse.build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
