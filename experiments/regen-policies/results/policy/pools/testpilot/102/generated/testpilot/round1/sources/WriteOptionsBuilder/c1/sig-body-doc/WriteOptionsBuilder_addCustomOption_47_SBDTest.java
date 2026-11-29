package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addCustomOption_47_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Add a custom option and verify it is stored
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "myValue");

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customMapField = optionsObj.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(optionsObj);

        assertEquals("myValue", customMap.get("myKey"));
        assertTrue("Custom map should contain the added key", customMap.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 2) Add the same key with a null value – it should be removed
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        assertFalse("Custom map should no longer contain the key after adding null", customMap.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3) Adding a null key must throw JsonIoException
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "anyValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException ex) {
            assertEquals("Custom option key must not be null.", ex.getMessage());
        }
    }
}
