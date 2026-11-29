package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_33_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test with closeStream set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        Field closeStreamField = WriteOptions.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("closeStream should be true when set to true", (Boolean) closeStreamField.get(optionsTrue));

        // Test with closeStream set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        assertFalse("closeStream should be false when set to false", (Boolean) closeStreamField.get(optionsFalse));
    }
}
