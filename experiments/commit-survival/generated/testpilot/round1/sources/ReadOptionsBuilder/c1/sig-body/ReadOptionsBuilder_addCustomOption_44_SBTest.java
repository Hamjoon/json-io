package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ReadOptionsBuilder_addCustomOption_44_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Normal add – the option should be stored
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "firstValue");

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customMapField = options.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        assertTrue("customOptions should contain the added key", customMap.containsKey("myKey"));
        assertEquals("firstValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 2) Overwrite existing key – the new value should replace the old one
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "secondValue");
        assertEquals("secondValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 3) Null value – the key should be removed from the map
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        assertFalse("customOptions should not contain the key after a null value", customMap.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 4) Null key – should throw JsonIoException
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "anyValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
