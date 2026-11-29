package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register several alias type names
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .aliasTypeName("com.example.Foo", "FooAlias")
                .aliasTypeName("com.example.Bar", "BarAlias")
                .aliasTypeName("org.test.FooBar", "FB");

        // Act – remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Use reflection to obtain the internal alias map from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the non‑matching entry remains
        assertEquals("Only one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining alias should be the one that does not match the pattern",
                aliasMap.containsKey("org.test.FooBar"));
        assertFalse("Alias for com.example.Foo should have been removed",
                aliasMap.containsKey("com.example.Foo"));
        assertFalse("Alias for com.example.Bar should have been removed",
                aliasMap.containsKey("com.example.Bar"));
    }
}
