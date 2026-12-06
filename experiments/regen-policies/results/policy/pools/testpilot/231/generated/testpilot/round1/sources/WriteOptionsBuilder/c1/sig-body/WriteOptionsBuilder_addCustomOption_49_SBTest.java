package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addCustomOption_49_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. add a non‑null custom option
        builder.addCustomOption("myKey", "myValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("myValue", customMap.get("myKey"));

        // 2. replace the value for the same key
        builder.addCustomOption("myKey", 123);
        assertEquals(123, customMap.get("myKey"));

        // 3. remove the key by passing a null value
        builder.addCustomOption("myKey", null);
        assertFalse(customMap.containsKey("myKey"));

        // 4. passing a null key must throw JsonIoException
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' map inside the options object
        Field customField = options.getClass().getDeclaredField("customOptions");
        customField.setAccessible(true);
        return (Map<String, Object>) customField.get(options);
    }
}
