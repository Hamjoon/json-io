package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SBDUTest {

    @Test
    public void testCloseStream() {
        // default behavior – closeStream should be true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // explicit false – closeStream should be false
        WriteOptions customOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false after calling closeStream(false)", customOptions.isCloseStream());
    }
}
