package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SUTest {

    @Test
    public void testCloseStream() {
        // Verify that closeStream(true) results in a ReadOptions with closeStream == true
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Verify that closeStream(false) results in a ReadOptions with closeStream == false
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
