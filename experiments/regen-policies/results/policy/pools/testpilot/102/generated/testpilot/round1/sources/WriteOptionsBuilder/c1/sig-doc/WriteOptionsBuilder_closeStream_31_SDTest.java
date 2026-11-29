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
        // The WriteOptions class exposes a public accessor isCloseStream()
        // If it does not exist we fall back to reflection.
        boolean defaultCloseStream;
        try {
            defaultCloseStream = defaultOptions.isCloseStream();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field f = WriteOptions.class.getDeclaredField("closeStream");
            f.setAccessible(true);
            defaultCloseStream = (Boolean) f.get(defaultOptions);
        }
        assertTrue("By default the stream should be closed", defaultCloseStream);

        // 2. Explicitly disable closing – closeStream should be false
        WriteOptions noCloseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        boolean noCloseStream;
        try {
            noCloseStream = noCloseOptions.isCloseStream();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field f = WriteOptions.class.getDeclaredField("closeStream");
            f.setAccessible(true);
            noCloseStream = (Boolean) f.get(noCloseOptions);
        }
        assertFalse("When closeStream(false) is called the option must be false", noCloseStream);

        // 3. Explicitly enable closing – closeStream should be true
        WriteOptions yesCloseOptions = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        boolean yesCloseStream;
        try {
            yesCloseStream = yesCloseOptions.isCloseStream();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field f = WriteOptions.class.getDeclaredField("closeStream");
            f.setAccessible(true);
            yesCloseStream = (Boolean) f.get(yesCloseOptions);
        }
        assertTrue("When closeStream(true) is called the option must be true", yesCloseStream);
    }
}
