package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // ---- add a custom option and verify it is stored ----
        builder.addCustomOption("myKey", "myValue");

        // use reflection to reach the private 'options.customOptions' map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        Field customMapField = optionsObj.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(optionsObj);

        assertTrue("Custom options map should contain the added key", customMap.containsKey("myKey"));
        assertEquals("Custom options map should store the correct value", "myValue", customMap.get("myKey"));

        // ---- replace the existing option with a new value ----
        builder.addCustomOption("myKey", 12345);
        assertEquals("Custom option should be overwritten with the new value", 12345, customMap.get("myKey"));

        // ---- remove the option by passing null as the value ----
        builder.addCustomOption("myKey", null);
        assertFalse("Custom options map should no longer contain the key after removal", customMap.containsKey("myKey"));

        // ---- verify that a null key throws the expected exception ----
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }
}
