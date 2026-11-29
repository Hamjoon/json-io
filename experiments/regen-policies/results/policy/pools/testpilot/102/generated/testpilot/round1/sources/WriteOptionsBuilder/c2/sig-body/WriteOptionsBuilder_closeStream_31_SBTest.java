package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_31_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Invoke closeStream(true) and verify the returned builder is the same instance
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the 'closeStream' flag inside the options object
        Field closeStreamFlag = options.getClass().getDeclaredField("closeStream");
        closeStreamFlag.setAccessible(true);

        // Verify that the flag was set to true
        boolean flagValue = (Boolean) closeStreamFlag.get(options);
        assertTrue("closeStream flag should be true after calling closeStream(true)", flagValue);

        // Now set the flag to false and verify the change
        builder.closeStream(false);
        boolean flagValueAfter = (Boolean) closeStreamFlag.get(options);
        assertFalse("closeStream flag should be false after calling closeStream(false)", flagValueAfter);
    }
}
