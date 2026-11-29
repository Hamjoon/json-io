package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register several alias → type name mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("AliasOne", "com.example.Foo")
                .aliasTypeName("AliasTwo", "com.example.Bar")
                .aliasTypeName("OtherAlias", "org.other.Baz");

        // Use reflection to obtain the internal alias map before removal
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        Field aliasMapField = readOptions.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(readOptions);

        // Verify that the three entries we added are present (ignore any pre‑populated entries)
        assertTrue("Pre‑condition: AliasOne should be present", aliasMap.containsKey("AliasOne"));
        assertTrue("Pre‑condition: AliasTwo should be present", aliasMap.containsKey("AliasTwo"));
        assertTrue("Pre‑condition: OtherAlias should be present", aliasMap.containsKey("OtherAlias"));

        // Act – remove all alias entries whose *type name* matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert – the two entries whose type names start with "com.example." have been removed
        assertFalse("AliasOne should have been removed", aliasMap.containsKey("AliasOne"));
        assertFalse("AliasTwo should have been removed", aliasMap.containsKey("AliasTwo"));
        assertTrue("Remaining entry should be the one with type name org.other.Baz",
                aliasMap.containsKey("OtherAlias"));
        assertEquals("org.other.Baz", aliasMap.get("OtherAlias"));
    }
}
