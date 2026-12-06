package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SBDUTest {

    @Test
    public void testCloseStream() {
        // default behaviour – closeStream should be true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertTrue("By default closeStream must be true", defaultOptions.isCloseStream());

        // explicit false – closeStream should be false
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder().closeStream(false);
        WriteOptions falseOptions = falseBuilder.build();
        assertFalse("When closeStream(false) is called the flag must be false", falseOptions.isCloseStream());

        // explicit true – closeStream should be true (overriding default)
        WriteOptionsBuilder trueBuilder = new WriteOptionsBuilder().closeStream(true);
        WriteOptions trueOptions = trueBuilder.build();
        assertTrue("When closeStream(true) is called the flag must be true", trueOptions.isCloseStream());
    }
}
