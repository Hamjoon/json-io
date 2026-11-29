package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_33_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable closeStream and capture the returned builder
        WriteOptionsBuilder returned = builder.closeStream(true);

        // Assert: the method returns the same builder (fluent API)
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options field should not be null after construction", options);

        // The 'options' object should have a private boolean field named 'closeStream'
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // Verify that the flag was set to true
        boolean flagValue = (boolean) closeStreamField.get(options);
        assertTrue("closeStream flag should be true after calling closeStream(true)", flagValue);

        // Act again: set the flag to false
        builder.closeStream(false);

        // Verify that the flag was updated to false
        boolean flagValueAfterReset = (boolean) closeStreamField.get(options);
        assertFalse("closeStream flag should be false after calling closeStream(false)", flagValueAfterReset);
    }
}
