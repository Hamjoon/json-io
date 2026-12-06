package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a custom option
        builder.addCustomOption("myKey", "myValue");

        // Use reflection to obtain the internal custom options map
        Field customOptionsField = WriteOptionsBuilder.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(builder);

        // Verify that the option was stored correctly
        assertNotNull("Custom options map should not be null after adding an option", customOptions);
        assertTrue("Custom options should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("Custom option value should match the one supplied", "myValue", customOptions.get("myKey"));

        // Add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);

        // Re‑read the map (the same instance is used, but we read it again for clarity)
        @SuppressWarnings("unchecked")
        Map<String, Object> afterRemoval = (Map<String, Object>) customOptionsField.get(builder);

        // Verify that the key has been removed
        assertFalse("Custom options should no longer contain the key after adding null", afterRemoval.containsKey("myKey"));
        // The map itself should still exist (empty) rather than being null
        assertNotNull("Custom options map should still exist after removal", afterRemoval);
    }
}
