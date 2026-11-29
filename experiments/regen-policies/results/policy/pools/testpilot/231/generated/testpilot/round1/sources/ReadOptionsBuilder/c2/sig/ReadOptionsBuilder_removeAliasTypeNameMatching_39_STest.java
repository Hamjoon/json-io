package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and add a few aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("a1", "com.example.Foo");
        builder.addAlias("a2", "com.example.Bar");
        builder.addAlias("a3", "org.test.Baz");

        // Act – remove aliases whose type name matches the given regex
        builder.removeAliasTypeNameMatching("com\\.example\\..*");

        // Access the private alias map inside the builder via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("aliasMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // Assert – only the non‑matching alias remains
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining alias key should be 'a3'", aliasMap.containsKey("a3"));
        assertEquals("Remaining alias value should be unchanged", "org.test.Baz", aliasMap.get("a3"));

        // Act – invoke the method with a pattern that matches nothing
        builder.removeAliasTypeNameMatching("non.existing.*");

        // Re‑read the map (the same instance is used)
        aliasMap = (Map<String, String>) mapField.get(builder);

        // Assert – the map is unchanged
        assertEquals("Map size should stay the same when pattern matches nothing", 1, aliasMap.size());
        assertTrue("Alias 'a3' should still be present", aliasMap.containsKey("a3"));
    }
}
