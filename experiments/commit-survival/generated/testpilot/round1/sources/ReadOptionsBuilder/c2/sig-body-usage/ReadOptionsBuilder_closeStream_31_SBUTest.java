package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SBUTest {

    @Test
    public void testCloseStream() {
        // Verify that closeStream(true) results in a ReadOptions with closeStream == true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.closeStream(true).build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Verify that closeStream(false) results in a ReadOptions with closeStream == false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.closeStream(false).build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
