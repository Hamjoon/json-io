package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomOption(String, Object)}.
 */
public class WriteOptionsBuilder_addCustomOption_47_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1. Adding a non‑null custom option should store it in the map.
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "myValue");

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customMapField = options.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        assertTrue("Custom options map should contain the added key", customMap.containsKey("myKey"));
        assertEquals("Custom options map should store the correct value", "myValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 2. Adding a null value for an existing key should remove that key.
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        assertFalse("Custom options map should no longer contain the key after a null value", customMap.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3. Passing a null key must throw JsonIoException with the expected message.
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "anything");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
