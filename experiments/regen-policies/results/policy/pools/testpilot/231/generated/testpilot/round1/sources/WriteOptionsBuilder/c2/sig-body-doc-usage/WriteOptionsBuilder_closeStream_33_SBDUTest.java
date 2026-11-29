package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // default (no call) should be true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        Field field = defaultOptions.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        assertTrue("Default closeStream should be true", (boolean) field.get(defaultOptions));

        // explicitly set to true
        WriteOptions trueOptions = new WriteOptionsBuilder().closeStream(true).build();
        field = trueOptions.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        assertTrue("closeStream(true) should result in true", (boolean) field.get(trueOptions));

        // explicitly set to false
        WriteOptions falseOptions = new WriteOptionsBuilder().closeStream(false).build();
        field = falseOptions.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        assertFalse("closeStream(false) should result in false", (boolean) field.get(falseOptions));
    }
}
