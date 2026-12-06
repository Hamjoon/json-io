package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_29_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Access the private 'closeStream' field via reflection
        Field closeStreamField = WriteOptionsBuilder.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // After setting true, the internal flag must be true
        assertTrue("closeStream flag should be true after calling closeStream(true)",
                (Boolean) closeStreamField.get(builder));

        // Now set the flag to false and verify the change
        builder.closeStream(false);
        assertFalse("closeStream flag should be false after calling closeStream(false)",
                (Boolean) closeStreamField.get(builder));
    }
}
