package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- add a non‑null custom option ----
        builder.addCustomOption("myKey", "myValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("myValue", customMap.get("myKey"));

        // ---- replace the existing value ----
        builder.addCustomOption("myKey", 123);
        // map reference is the same, no need to re‑fetch
        assertEquals(123, customMap.get("myKey"));

        // ---- remove the option by passing null value ----
        builder.addCustomOption("myKey", null);
        assertFalse(customMap.containsKey("myKey"));

        // ---- null key must throw JsonIoException ----
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception
        }
    }

    /**
     * Uses reflection to obtain the internal customOptions map from the builder.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsInstance = optionsField.get(builder);

        // Access the private 'customOptions' field inside the WriteOptions instance
        Field customOptionsField = optionsInstance.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        return (Map<String, Object>) customOptionsField.get(optionsInstance);
    }
}
