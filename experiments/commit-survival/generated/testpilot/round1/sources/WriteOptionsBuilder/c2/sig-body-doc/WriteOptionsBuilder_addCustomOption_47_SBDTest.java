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
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertTrue("Custom options should contain the added key", customMap.containsKey("myKey"));
        assertEquals("Custom option value should match the one added", "myValue", customMap.get("myKey"));

        // add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);
        customMap = getCustomOptionsMap(builder);
        assertFalse("Custom options should not contain the key after adding null value", customMap.containsKey("myKey"));

        // verify that a null key causes the expected exception
        try {
            builder.addCustomOption(null, "any");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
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

        // The 'options' object has a private field named 'customOptions' (Map<String,Object>)
        Field customField = options.getClass().getDeclaredField("customOptions");
        customField.setAccessible(true);
        return (Map<String, Object>) customField.get(options);
    }
}
