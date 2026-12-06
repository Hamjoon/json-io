package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register a few alias → class name pairs
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("A", "com.example.Foo");
        builder.aliasTypeName("B", "com.example.Bar");
        builder.aliasTypeName("C", "org.test.Baz");

        // Use reflection to obtain the internal alias map for verification
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Pre‑condition: all three entries are present
        assertEquals("Pre‑condition failed: expected three alias entries", 3, aliasMap.size());
        assertTrue(aliasMap.containsValue("com.example.Foo"));
        assertTrue(aliasMap.containsValue("com.example.Bar"));
        assertTrue(aliasMap.containsValue("org.test.Baz"));

        // Act – remove aliases whose fully‑qualified class name matches the pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert – only the non‑matching entry remains
        assertEquals("Only one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be org.test.Baz", aliasMap.containsValue("org.test.Baz"));
        assertFalse("com.example.Foo should have been removed", aliasMap.containsValue("com.example.Foo"));
        assertFalse("com.example.Bar should have been removed", aliasMap.containsValue("com.example.Bar"));
    }
}
