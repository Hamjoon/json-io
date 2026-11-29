package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior – the builder should create options that close the stream
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly disable closing the stream
        ReadOptionsBuilder falseBuilder = new ReadOptionsBuilder();
        ReadOptions falseOptions = falseBuilder.closeStream(false).build();
        assertFalse("closeStream(false) should result in isCloseStream() == false", falseOptions.isCloseStream());

        // Explicitly enable closing the stream
        ReadOptionsBuilder trueBuilder = new ReadOptionsBuilder();
        ReadOptions trueOptions = trueBuilder.closeStream(true).build();
        assertTrue("closeStream(true) should result in isCloseStream() == true", trueOptions.isCloseStream());
    }
}
