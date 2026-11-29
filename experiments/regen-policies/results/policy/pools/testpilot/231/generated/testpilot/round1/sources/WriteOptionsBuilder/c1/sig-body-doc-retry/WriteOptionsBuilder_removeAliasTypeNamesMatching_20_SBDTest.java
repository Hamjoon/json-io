package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SBDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a Map<String,String> called 'aliasTypeNames'
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Ensure we start from a clean state – the builder may contain default aliases
        aliasMap.clear();

        // Populate the map with a few entries
        aliasMap.put("com.example.Foo", "F");
        aliasMap.put("com.example.Bar", "B");
        aliasMap.put("org.test.Baz", "Z");

        // Verify initial state
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));

        // Remove aliases that match the pattern "com.example.*"
        builder.removeAliasTypeNamesMatching("com.example.*");

        // After removal only the non‑matching entry should remain
        assertEquals(1, aliasMap.size());
        assertFalse(aliasMap.containsKey("com.example.Foo"));
        assertFalse(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
    }
}
