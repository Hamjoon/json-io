package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // 1. Normal add – the value should be stored.
        builder.addCustomOption("myKey", "myValue");
        Object stored = getCustomOption(builder, "myKey");
        assertEquals("myValue", stored);

        // 2. Adding a null value – the entry should be removed.
        builder.addCustomOption("myKey", null);
        assertNull(getCustomOption(builder, "myKey"));

        // 3. Null key – should throw an exception with the expected message.
        try {
            builder.addCustomOption(null, "any");
            fail("Expected an exception when key is null");
        } catch (RuntimeException e) {
            // JsonIoException extends RuntimeException; we only care about the message.
            assertTrue(e.getMessage().contains("Custom option key must not be null"));
        }
    }

    /**
     * Uses reflection to retrieve the value stored in the builder's customOptions map.
     */
    @SuppressWarnings("unchecked")
    private Object getCustomOption(ReadOptionsBuilder builder, String key) throws Exception {
        // ReadOptionsBuilder has a private field named 'options' that holds the ReadOptions instance.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The ReadOptions instance has a private field named 'customOptions' (a Map<String,Object>).
        Field customMapField = options.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        return customMap.get(key);
    }
}
