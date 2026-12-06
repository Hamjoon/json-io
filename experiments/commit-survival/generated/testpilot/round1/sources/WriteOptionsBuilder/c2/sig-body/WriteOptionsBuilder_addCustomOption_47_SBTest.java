package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- Add a non‑null custom option and verify it is stored ----
        builder.addCustomOption("myKey", "myValue");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'customOptions' map
        Field customMapField = options.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        // Verify the map now contains the entry we added
        assertTrue("customOptions should contain the added key", customMap.containsKey("myKey"));
        assertEquals("customOptions should store the correct value", "myValue", customMap.get("myKey"));

        // ---- Add a null value for the same key and verify removal ----
        builder.addCustomOption("myKey", null);
        // The map should no longer contain the key
        assertFalse("customOptions should have removed the key when null value supplied", customMap.containsKey("myKey"));

        // ---- Verify that a null key throws the expected exception ----
        try {
            builder.addCustomOption(null, "anything");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
