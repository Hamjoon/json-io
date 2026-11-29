package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Default behaviour – closeStream should be true when not explicitly set
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        boolean defaultCloseStream = getCloseStreamValue(defaultOptions);
        assertTrue("By default the stream should be closed", defaultCloseStream);

        // 2. Explicitly disable closing – closeStream should be false
        WriteOptions noCloseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        boolean noCloseStream = getCloseStreamValue(noCloseOptions);
        assertFalse("When closeStream(false) is called the option must be false", noCloseStream);

        // 3. Explicitly enable closing – closeStream should be true
        WriteOptions yesCloseOptions = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        boolean yesCloseStream = getCloseStreamValue(yesCloseOptions);
        assertTrue("When closeStream(true) is called the option must be true", yesCloseStream);
    }

    /**
     * Retrieves the value of the closeStream option from a WriteOptions instance.
     * Tries to call the public accessor {@code isCloseStream()} if it exists;
     * otherwise falls back to accessing the private {@code closeStream} field via reflection.
     */
    private static boolean getCloseStreamValue(WriteOptions options) throws Exception {
        try {
            // Prefer the public accessor if it exists
            java.lang.reflect.Method accessor = WriteOptions.class.getMethod("isCloseStream");
            return (Boolean) accessor.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback to the private field
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("closeStream");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        }
    }
}
