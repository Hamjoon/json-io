package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register a few aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("com.example.Foo", "F");
        builder.addAlias("com.example.Bar", "B");
        builder.addAlias("org.test.Baz", "Z");

        // Verify the initial state contains all three entries
        Map<String, String> before = getAliasMap(builder);
        assertEquals("Initial alias map should contain three entries", 3, before.size());
        assertTrue(before.containsKey("com.example.Foo"));
        assertTrue(before.containsKey("com.example.Bar"));
        assertTrue(before.containsKey("org.test.Baz"));

        // Act – remove aliases whose fully‑qualified type name matches the pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert – only the non‑matching entry remains
        Map<String, String> after = getAliasMap(builder);
        assertEquals("Only one alias should remain after removal", 1, after.size());
        assertTrue("Remaining alias should be for org.test.Baz", after.containsKey("org.test.Baz"));
        assertEquals("Z", after.get("org.test.Baz"));
    }

    /**
     * Uses reflection to obtain the internal alias map from a ReadOptionsBuilder instance.
     * The field name in the current json‑io implementation is {@code aliasMap}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(ReadOptionsBuilder builder) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasMap");
        field.setAccessible(true);
        return (Map<String, String>) field.get(builder);
    }
}
