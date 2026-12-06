package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register several alias type names
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("com.example.Foo", "FooAlias")
                .aliasTypeName("com.example.Bar", "BarAlias")
                .aliasTypeName("org.test.FooBar", "FooBarAlias")
                .aliasTypeName("com.example.sub.Baz", "BazAlias");

        // Act – remove all alias entries whose original type name matches the pattern "com.example.*"
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Use reflection to obtain the internal alias map from the builder's options
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the non‑matching entry remains
        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the one that does not match the pattern",
                aliasMap.containsKey("org.test.FooBar"));
        assertEquals("Alias value should be preserved", "FooBarAlias", aliasMap.get("org.test.FooBar"));
    }
}
