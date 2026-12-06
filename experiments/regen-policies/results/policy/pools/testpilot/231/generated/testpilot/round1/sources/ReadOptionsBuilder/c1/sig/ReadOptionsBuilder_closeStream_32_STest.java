package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'closeStream' field
        Field closeStreamField = ReadOptionsBuilder.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("closeStream flag should be true after setting true", (Boolean) closeStreamField.get(builder));

        // Change the flag to false and verify the change
        builder.closeStream(false);
        assertFalse("closeStream flag should be false after setting false", (Boolean) closeStreamField.get(builder));
    }
}
