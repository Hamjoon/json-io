package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_SBDTest {

    @Test
    public void testAddCustomOption() {
        // 1. Normal addition – the option should be stored in the built ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "myValue");
        ReadOptions opts = builder.build();

        // Verify that the custom option is present
        assertEquals("Custom option value must match the one added",
                "myValue", opts.getCustomOption("myKey"));

        // 2. Adding a null value for an existing key should remove that entry
        builder.addCustomOption("myKey", null);
        opts = builder.build();

        // Verify that the custom option has been removed
        assertNull("Custom option should have been removed when null value supplied",
                opts.getCustomOption("myKey"));

        // 3. Supplying a null key must throw JsonIoException with the expected message
        try {
            builder.addCustomOption(null, "anything");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
