package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder – by default the closeStream flag should be true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private field that stores the flag
        Field closeStreamField = ReadOptionsBuilder.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // Verify default value (true)
        assertEquals("Default closeStream should be true", Boolean.TRUE, closeStreamField.get(builder));

        // Set the flag to false and verify
        builder.closeStream(false);
        assertEquals("closeStream should be false after calling closeStream(false)", Boolean.FALSE,
                closeStreamField.get(builder));

        // Set the flag back to true and verify
        builder.closeStream(true);
        assertEquals("closeStream should be true after calling closeStream(true)", Boolean.TRUE,
                closeStreamField.get(builder));
    }
}
