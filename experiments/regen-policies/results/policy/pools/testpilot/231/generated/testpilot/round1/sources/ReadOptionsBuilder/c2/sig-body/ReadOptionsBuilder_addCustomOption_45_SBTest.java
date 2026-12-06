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

        // ---------- add a non‑null option ----------
        builder.addCustomOption("myKey", "myValue");

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customMapField = options.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        // Verify the option was added
        assertTrue("customOptions should contain the key after addition", customMap.containsKey("myKey"));
        assertEquals("customOptions should store the correct value", "myValue", customMap.get("myKey"));

        // ---------- overwrite the same key ----------
        builder.addCustomOption("myKey", "newValue");
        assertEquals("customOptions should overwrite the existing value", "newValue", customMap.get("myKey"));

        // ---------- remove the key by passing null value ----------
        builder.addCustomOption("myKey", null);
        assertFalse("customOptions should not contain the key after removal", customMap.containsKey("myKey"));

        // ---------- null key should throw JsonIoException ----------
        try {
            builder.addCustomOption(null, "anything");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
