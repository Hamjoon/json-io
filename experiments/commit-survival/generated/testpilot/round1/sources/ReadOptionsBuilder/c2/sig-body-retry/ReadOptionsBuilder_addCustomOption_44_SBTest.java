package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_SBTest {

    @Test
    public void testAddCustomOption() {
        // Normal addition
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "firstValue");
        assertEquals("firstValue", builder.build().getCustomOption("myKey"));

        // Overwrite existing key with a new non‑null value
        builder.addCustomOption("myKey", "secondValue");
        assertEquals("secondValue", builder.build().getCustomOption("myKey"));

        // Null value removes the key
        builder.addCustomOption("myKey", null);
        assertFalse("Key should have been removed when value is null",
                builder.build().getCustomOptions().containsKey("myKey"));

        // Null key must throw JsonIoException with the expected message
        try {
            new ReadOptionsBuilder().addCustomOption(null, "anyValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
