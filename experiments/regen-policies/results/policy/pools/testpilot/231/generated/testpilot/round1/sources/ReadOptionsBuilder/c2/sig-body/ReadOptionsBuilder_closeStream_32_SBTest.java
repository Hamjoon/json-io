package com.cedarsoftware.io;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_32_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable close‑stream handling and capture the returned builder
        ReadOptionsBuilder returned = builder.closeStream(true);

        // Assert: the builder returns itself (fluent API)
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Build the options object that the builder creates
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Use reflection to read the private 'closeStream' field from the options instance
        Field closeStreamField = readOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean closeStreamValue = (boolean) closeStreamField.get(readOptions);

        // Verify that the flag was correctly set to true
        assertTrue("The closeStream flag should be true after calling closeStream(true)", closeStreamValue);
    }
}
