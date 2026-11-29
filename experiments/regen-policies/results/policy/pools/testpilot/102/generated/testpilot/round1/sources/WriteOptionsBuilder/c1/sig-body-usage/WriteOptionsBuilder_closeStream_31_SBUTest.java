package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_31_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test with closeStream set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.closeStream(true).build();
        boolean flagTrue = (boolean) getCloseStreamField(optionsTrue);
        assertTrue("closeStream should be true when set to true", flagTrue);

        // Test with closeStream set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.closeStream(false).build();
        boolean flagFalse = (boolean) getCloseStreamField(optionsFalse);
        assertFalse("closeStream should be false when set to false", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code closeStream} field from a {@link WriteOptions}
     * instance. This avoids reliance on any public accessor that may not exist.
     */
    private static Object getCloseStreamField(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("closeStream");
        field.setAccessible(true);
        return field.get(options);
    }
}
