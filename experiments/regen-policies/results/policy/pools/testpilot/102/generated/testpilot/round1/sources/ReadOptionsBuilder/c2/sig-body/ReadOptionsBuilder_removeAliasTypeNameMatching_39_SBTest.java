package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register a few alias‑type name pairs
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAliasTypeName("FooAlias", "com.example.Foo");
        builder.addAliasTypeName("BarAlias", "com.example.Bar");
        builder.addAliasTypeName("BazAlias", "org.test.Baz");

        // Act – remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert – use reflection to obtain the internal alias map and verify the result
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Only the entry whose type name does NOT match the pattern should remain
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining alias should be BazAlias", aliasMap.containsKey("BazAlias"));
        assertEquals("org.test.Baz", aliasMap.get("BazAlias"));
    }
}
