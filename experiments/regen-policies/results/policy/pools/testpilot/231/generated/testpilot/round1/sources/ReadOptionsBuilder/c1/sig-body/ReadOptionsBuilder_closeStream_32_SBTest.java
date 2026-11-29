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

        // Verify that the method returns the same builder instance
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Obtain the private 'closeStream' flag inside the options object
        Field closeStreamFlag = options.getClass().getDeclaredField("closeStream");
        closeStreamFlag.setAccessible(true);

        // Verify that the flag was set to true
        boolean flagValue = (boolean) closeStreamFlag.get(options);
        assertTrue("closeStream flag should be true after calling closeStream(true)", flagValue);

        // Now set the flag to false and verify the change
        builder.closeStream(false);
        boolean flagValueAfter = (boolean) closeStreamFlag.get(options);
        assertFalse("closeStream flag should be false after calling closeStream(false)", flagValueAfter);
    }
}
