package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and inject a known alias map via reflection
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'aliasTypeNames' map inside the options object
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Ensure we start from a clean slate – the builder may contain many default entries
        aliasMap.clear();

        // Populate the map with several entries, some matching the pattern and some not
        aliasMap.put("A", "com.example.Foo");
        aliasMap.put("B", "com.example.Bar");
        aliasMap.put("C", "org.other.Baz");

        // Pre‑condition check
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsValue("com.example.Foo"));
        assertTrue(aliasMap.containsValue("com.example.Bar"));
        assertTrue(aliasMap.containsValue("org.other.Baz"));

        // Act: remove aliases whose type name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert: only the non‑matching entry should remain
        assertEquals(1, aliasMap.size());
        assertTrue(aliasMap.containsValue("org.other.Baz"));
        assertFalse(aliasMap.containsValue("com.example.Foo"));
        assertFalse(aliasMap.containsValue("com.example.Bar"));
    }
}
