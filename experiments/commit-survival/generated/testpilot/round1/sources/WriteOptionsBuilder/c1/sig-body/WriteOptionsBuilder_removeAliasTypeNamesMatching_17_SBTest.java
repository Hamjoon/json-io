package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a Map<String, Class<?>> called 'aliasTypeNames'
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);

        // Populate the map with a few entries
        aliasMap.put("com.example.Foo", String.class);
        aliasMap.put("com.example.Bar", Integer.class);
        aliasMap.put("org.test.Baz", Double.class);
        aliasMap.put("com.example.sub.SubFoo", Long.class);

        // Verify initial state
        assertEquals(4, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("com.example.sub.SubFoo"));

        // Remove alias type names that match the wildcard pattern "com.example.*"
        builder.removeAliasTypeNamesMatching("com.example.*");

        // After removal, only the non‑matching entry should remain
        assertEquals(1, aliasMap.size());
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertFalse(aliasMap.containsKey("com.example.Foo"));
        assertFalse(aliasMap.containsKey("com.example.Bar"));
        assertFalse(aliasMap.containsKey("com.example.sub.SubFoo"));
    }
}
