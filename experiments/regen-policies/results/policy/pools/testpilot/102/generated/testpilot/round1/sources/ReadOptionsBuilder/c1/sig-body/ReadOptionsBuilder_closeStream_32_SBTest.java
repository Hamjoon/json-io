package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_32_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call closeStream(true) and verify method chaining
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field and its 'closeStream' flag
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // Verify that the flag was set to true
        assertTrue("closeStream flag should be true after calling closeStream(true)",
                (Boolean) closeStreamField.get(options));

        // Now set the flag to false and verify the change
        builder.closeStream(false);
        assertFalse("closeStream flag should be false after calling closeStream(false)",
                (Boolean) closeStreamField.get(options));
    }
}
