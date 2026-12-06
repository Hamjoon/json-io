package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");
        Object stored = getCustomOptionFromBuilder(builder, "myKey");
        assertEquals("myValue", stored);

        // add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);
        Object removed = getCustomOptionFromBuilder(builder, "myKey");
        assertNull(removed);
    }

    /**
     * Uses reflection to read the private {@code customOptions} map that holds the custom
     * options added via {@link WriteOptionsBuilder#addCustomOption(String, Object)}.
     * <p>
     * In recent versions of json‑io the map lives inside a {@code WriteOptions} instance
     * held by the builder (field name {@code options}). Older versions kept the map
     * directly in the builder (field name {@code customOptions}). This helper works
     * with both layouts.
     *
     * @param builder the builder under test
     * @param key     the custom option key
     * @return the value associated with {@code key}, or {@code null} if absent
     */
    @SuppressWarnings("unchecked")
    private static Object getCustomOptionFromBuilder(WriteOptionsBuilder builder, String key) throws Exception {
        // First try the newer layout: builder -> options -> customOptions
        try {
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            Field customField = options.getClass().getDeclaredField("customOptions");
            customField.setAccessible(true);
            Map<String, Object> map = (Map<String, Object>) customField.get(options);
            return map.get(key);
        } catch (NoSuchFieldException ignored) {
            // Fall back to the older layout where the map is directly in the builder
            Field customField = WriteOptionsBuilder.class.getDeclaredField("customOptions");
            customField.setAccessible(true);
            Map<String, Object> map = (Map<String, Object>) customField.get(builder);
            return map.get(key);
        }
    }
}
