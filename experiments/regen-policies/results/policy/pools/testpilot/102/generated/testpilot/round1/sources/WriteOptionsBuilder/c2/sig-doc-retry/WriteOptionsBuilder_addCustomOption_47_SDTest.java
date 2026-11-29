package com.cedarsoftware.io;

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

        // Build the WriteOptions instance and obtain the internal custom options map via reflection
        WriteOptions writeOptions = builder.build();

        Field customOptionsField = WriteOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(writeOptions);

        // Verify that the option was stored correctly
        assertNotNull("Custom options map should not be null after adding an option", customOptions);
        assertTrue("Custom options map should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("Custom options map should contain the correct value", "myValue", customOptions.get("myKey"));

        // Add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);

        // Build a new WriteOptions instance after the removal
        WriteOptions writeOptionsAfterRemoval = builder.build();

        // Re‑read the map from the new instance
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptionsAfterRemoval = (Map<String, Object>) customOptionsField.get(writeOptionsAfterRemoval);

        // Verify that the key has been removed
        assertFalse("Custom options map should not contain the key after adding a null value",
                    customOptionsAfterRemoval.containsKey("myKey"));
    }
}
