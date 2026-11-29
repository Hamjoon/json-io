package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Verify that closeStream(true) results in a WriteOptions with closeStream == true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", getCloseStreamFlag(optionsTrue));

        // Verify that closeStream(false) results in a WriteOptions with closeStream == false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", getCloseStreamFlag(optionsFalse));
    }

    /**
     * Uses reflection to read the private/protected {@code closeStream} field from a WriteOptions instance.
     *
     * @param options the WriteOptions instance created by the builder
     * @return the value of the {@code closeStream} flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean getCloseStreamFlag(WriteOptions options) throws Exception {
        java.lang.reflect.Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        return field.getBoolean(options);
    }
}
