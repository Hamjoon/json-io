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

        // Pre‑condition: the three entries we added are present (do not assert exact size,
        // because the underlying map may contain default entries)
        assertTrue("Pre‑condition failed: expected alias for com.example.Foo",
                aliasMap.containsValue("com.example.Foo"));
        assertTrue("Pre‑condition failed: expected alias for com.example.Bar",
                aliasMap.containsValue("com.example.Bar"));
        assertTrue("Pre‑condition failed: expected alias for org.test.Baz",
                aliasMap.containsValue("org.test.Baz"));

        int sizeBeforeRemoval = aliasMap.size();

        // Act – remove aliases whose fully‑qualified class name matches the pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert – the two matching entries have been removed, the non‑matching entry remains
        assertFalse("com.example.Foo should have been removed", aliasMap.containsValue("com.example.Foo"));
        assertFalse("com.example.Bar should have been removed", aliasMap.containsValue("com.example.Bar"));
        assertTrue("Remaining entry should be org.test.Baz", aliasMap.containsValue("org.test.Baz"));

        // The map size should have decreased by exactly two entries
        assertEquals("Map size should have decreased by two after removal",
                sizeBeforeRemoval - 2, aliasMap.size());
    }
}
