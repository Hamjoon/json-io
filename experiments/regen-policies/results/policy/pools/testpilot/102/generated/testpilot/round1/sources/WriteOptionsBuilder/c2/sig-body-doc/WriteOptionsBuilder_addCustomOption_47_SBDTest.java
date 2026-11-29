package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Adding a custom option should store the key/value pair
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "myValue");
        // Build the WriteOptions instance to inspect the internal map
        WriteOptions options = builder.build();

        // Use reflection to get the private 'customOptions' map from WriteOptions
        Field customOptionsField = WriteOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);

        assertNotNull("customOptions map should not be null after adding an entry", customOptions);
        assertTrue("customOptions should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("customOptions should store the correct value", "myValue", customOptions.get("myKey"));

        // -----------------------------------------------------------------
        // 2) Adding the same key with a null value should remove the entry
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        WriteOptions optionsAfterRemoval = builder.build();

        Field customOptionsField2 = WriteOptions.class.getDeclaredField("customOptions");
        customOptionsField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptionsAfterRemoval = (Map<String, Object>) customOptionsField2.get(optionsAfterRemoval);

        assertFalse("customOptions should no longer contain the key after removal", 
                    customOptionsAfterRemoval.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3) Passing a null key must throw JsonIoException
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "someValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // Expected exception – verify the message is meaningful
            assertTrue("Exception message should mention null key", 
                       e.getMessage().contains("Custom option key must not be null"));
        }
    }
}
