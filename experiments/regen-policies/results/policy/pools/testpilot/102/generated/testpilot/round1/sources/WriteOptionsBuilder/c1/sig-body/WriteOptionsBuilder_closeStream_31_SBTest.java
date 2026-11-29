package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_31_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the method returns the same builder instance (fluent API)
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Verify that the 'closeStream' flag inside the options object is set to true
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean closeStreamValue = (boolean) closeStreamField.get(options);
        assertTrue("closeStream flag should be true after calling closeStream(true)", closeStreamValue);

        // Change the flag to false and verify the change
        builder.closeStream(false);
        closeStreamValue = (boolean) closeStreamField.get(options);
        assertFalse("closeStream flag should be false after calling closeStream(false)", closeStreamValue);
    }
}
