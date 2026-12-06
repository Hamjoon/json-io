package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addCustomOption_47_SBTest {

    @Test
    public void testAddCustomOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- add a non‑null custom option ----
        builder.addCustomOption("myKey", "myValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("myValue", customMap.get("myKey"));

        // ---- replace the value for the same key ----
        builder.addCustomOption("myKey", 123);
        assertEquals(123, customMap.get("myKey"));

        // ---- remove the key by passing a null value ----
        builder.addCustomOption("myKey", null);
        assertFalse(customMap.containsKey("myKey"));

        // ---- null key must throw JsonIoException ----
        try {
            builder.addCustomOption(null, "any");
            fail("Expected JsonIoException for null key");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Custom option key must not be null"));
        }
    }

    /**
     * Uses reflection to obtain the internal customOptions map from a WriteOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) {
        try {
            // WriteOptionsBuilder has a private field named 'options'
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The 'options' object has a private field named 'customOptions' (a Map)
            Field customOptionsField = options.getClass().getDeclaredField("customOptions");
            customOptionsField.setAccessible(true);
            return (Map<String, Object>) customOptionsField.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access customOptions map via reflection", e);
        }
    }
}
