package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_29_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // Builder with closeStream set to true (default)
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .closeStream(true)
                .build();

        // Builder with closeStream set to false
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .closeStream(false)
                .build();

        // Use reflection to read the private 'closeStream' field from WriteOptions
        Field closeStreamField = WriteOptions.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        Boolean closeTrue = (Boolean) closeStreamField.get(optionsTrue);
        Boolean closeFalse = (Boolean) closeStreamField.get(optionsFalse);

        assertTrue("closeStream should be true when set to true", closeTrue);
        assertFalse("closeStream should be false when set to false", closeFalse);
    }
}
