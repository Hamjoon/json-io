package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SBDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register a few alias entries
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("org.test.Bar", "BarAlias");
        builder.aliasTypeName("com.example.sub.FooBar", "FooBarAlias");

        // Act – remove all alias entries whose fully‑qualified class name starts with "com.example."
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Use reflection to obtain the internal alias map from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the entry that does NOT match the pattern remains
        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the one for org.test.Bar",
                aliasMap.containsKey("org.test.Bar"));
        assertEquals("BarAlias", aliasMap.get("org.test.Bar"));
    }
}
