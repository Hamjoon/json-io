package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register several alias → type name pairs
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("foo", "com.example.Foo");
        builder.aliasTypeName("bar", "com.example.Bar");
        builder.aliasTypeName("baz", "org.test.Baz");

        // Act – remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Use reflection to obtain the internal alias map from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the non‑matching entry should remain
        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the one with type name org.test.Baz",
                aliasMap.containsKey("baz") && "org.test.Baz".equals(aliasMap.get("baz")));

        // Additional sanity check – removing with a pattern that matches nothing leaves the map unchanged
        builder.removeAliasTypeNameMatching("non.existing.*");
        assertEquals("Map size should stay the same when pattern matches nothing", 1, aliasMap.size());
    }
}
