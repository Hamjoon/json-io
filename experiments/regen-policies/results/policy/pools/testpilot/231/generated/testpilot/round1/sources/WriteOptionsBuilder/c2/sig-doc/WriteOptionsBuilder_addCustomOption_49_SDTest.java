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
     * Uses reflection to read the private {@code customOptions} map inside {@link WriteOptionsBuilder}
     * and returns the value associated with the supplied key (or {@code null} if the key is absent).
     */
    @SuppressWarnings("unchecked")
    private static Object getCustomOptionFromBuilder(WriteOptionsBuilder builder, String key) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        Map<String, Object> map = (Map<String, Object>) field.get(builder);
        return map.get(key);
    }
}
