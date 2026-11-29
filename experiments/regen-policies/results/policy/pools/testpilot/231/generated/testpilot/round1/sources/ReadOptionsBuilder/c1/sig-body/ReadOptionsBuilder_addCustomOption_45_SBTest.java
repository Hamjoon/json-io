package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ReadOptionsBuilder_addCustomOption_45_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customOptionsField = options.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);

        // 1. Adding a non‑null key/value pair should store it
        builder.addCustomOption("key1", "value1");
        assertEquals("value1", customOptions.get("key1"));

        // 2. Adding the same key with a different value should overwrite the previous value
        builder.addCustomOption("key1", "value2");
        assertEquals("value2", customOptions.get("key1"));
        assertEquals(1, customOptions.size());

        // 3. Adding a null value should remove the key from the map
        builder.addCustomOption("key1", null);
        assertFalse(customOptions.containsKey("key1"));
        assertTrue(customOptions.isEmpty());

        // 4. Adding a null key should throw JsonIoException
        try {
            builder.addCustomOption(null, "someValue");
            fail("Expected JsonIoException to be thrown for null key");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
