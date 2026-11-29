package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Access the private 'closeStream' field inside the options object
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // -----------------------------------------------------------------
        // Verify that calling closeStream(true) sets the flag to true and
        // returns the same builder instance.
        // -----------------------------------------------------------------
        WriteOptionsBuilder returnedBuilderTrue = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returnedBuilderTrue);
        assertTrue("closeStream flag should be true after closeStream(true)",
                (Boolean) closeStreamField.get(options));

        // -----------------------------------------------------------------
        // Verify that calling closeStream(false) sets the flag to false and
        // still returns the same builder instance.
        // -----------------------------------------------------------------
        WriteOptionsBuilder returnedBuilderFalse = builder.closeStream(false);
        assertSame("closeStream should return the same builder instance", builder, returnedBuilderFalse);
        assertFalse("closeStream flag should be false after closeStream(false)",
                (Boolean) closeStreamField.get(options));
    }
}
