package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_SBDTest {

    @Test
    public void testAddCustomOption() {
        // 1. Normal addition – the option should be stored in the built ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "myValue");
        ReadOptions opts = builder.build();
        Map<String, Object> custom = opts.getCustomOptions();
        assertNotNull("Custom options map must not be null", custom);
        assertEquals("Custom option value must match the one added", "myValue", custom.get("myKey"));

        // 2. Adding a null value for an existing key should remove that entry
        builder.addCustomOption("myKey", null);
        opts = builder.build();
        custom = opts.getCustomOptions();
        assertFalse("Custom option should have been removed when null value supplied", custom.containsKey("myKey"));

        // 3. Supplying a null key must throw JsonIoException with the expected message
        try {
            builder.addCustomOption(null, "anything");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
