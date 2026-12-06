package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_29_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // Verify that calling closeStream(true) sets the internal flag to true
        // and returns the same builder instance.
        // --------------------------------------------------------------------
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object must not be null", options);

        // Access the private 'closeStream' flag inside the options object
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean flagTrue = (boolean) closeStreamField.get(options);
        assertTrue("closeStream flag should be true after closeStream(true)", flagTrue);

        // --------------------------------------------------------------------
        // Verify that calling closeStream(false) updates the flag to false.
        // --------------------------------------------------------------------
        builder.closeStream(false);
        boolean flagFalse = (boolean) closeStreamField.get(options);
        assertFalse("closeStream flag should be false after closeStream(false)", flagFalse);
    }
}
