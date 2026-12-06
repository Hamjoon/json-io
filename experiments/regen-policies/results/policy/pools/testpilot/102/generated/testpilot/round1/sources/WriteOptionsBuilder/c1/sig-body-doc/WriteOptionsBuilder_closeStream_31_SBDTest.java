package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code closeStream(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the default value of the underlying {@code closeStream}
 * flag is {@code true} and that invoking {@code closeStream(false)} correctly
 * updates the flag to {@code false}.
 */
public class WriteOptionsBuilder_closeStream_31_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder – the default should close the stream.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'closeStream' flag inside the options object.
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // Verify the default is true.
        assertTrue("Default closeStream should be true", (Boolean) closeStreamField.get(options));

        // Change the flag to false via the public API.
        builder.closeStream(false);

        // Re‑read the flag – it should now be false.
        Object updatedOptions = optionsField.get(builder);
        assertFalse("closeStream should be false after calling closeStream(false)",
                (Boolean) closeStreamField.get(updatedOptions));
    }
}
