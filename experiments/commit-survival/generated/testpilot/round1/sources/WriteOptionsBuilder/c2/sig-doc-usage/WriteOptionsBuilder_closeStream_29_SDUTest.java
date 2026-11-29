package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_29_SDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Build options with closeStream set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        // Build options with closeStream set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        // Use reflection to read the private 'closeStream' field from WriteOptions
        Field closeStreamField = WriteOptions.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        boolean actualTrue = (Boolean) closeStreamField.get(optionsTrue);
        boolean actualFalse = (Boolean) closeStreamField.get(optionsFalse);

        // Verify that the flag was correctly stored
        assertTrue("closeStream should be true when set to true", actualTrue);
        assertFalse("closeStream should be false when set to false", actualFalse);
    }
}
