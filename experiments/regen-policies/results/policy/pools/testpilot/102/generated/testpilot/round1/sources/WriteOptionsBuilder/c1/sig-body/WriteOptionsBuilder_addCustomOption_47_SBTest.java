package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_addCustomOption_47_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. Add a non‑null custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("myValue", customMap.get("myKey"));

        // 2. Overwrite the same key with a different value
        builder.addCustomOption("myKey", 123);
        assertEquals(123, customMap.get("myKey"));

        // 3. Pass a null value – the key should be removed from the map
        builder.addCustomOption("myKey", null);
        assertFalse(customMap.containsKey("myKey"));

        // 4. Passing a null key must throw JsonIoException
        try {
            builder.addCustomOption(null, "anyValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }

    /**
     * Uses reflection to obtain the internal customOptions map from the builder.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named 'options'
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object (WriteOptions) has a private field named 'customOptions'
        Field customOptionsField = options.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        return (Map<String, Object>) customOptionsField.get(options);
    }
}
