package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add several alias → type name entries
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("aliasFoo", "com.example.Foo")
                .aliasTypeName("aliasBar", "com.example.Bar")
                .aliasTypeName("aliasBaz", "org.test.Baz")
                .aliasTypeName("aliasQux", "com.example.Qux");

        // Act: remove all alias entries whose *type name* matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Use reflection to obtain the internal alias map (values are the fully‑qualified type names)
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert: only the non‑matching entry remains
        assertEquals("Only one entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the org.test.Baz mapping",
                aliasMap.containsKey("aliasBaz") && "org.test.Baz".equals(aliasMap.get("aliasBaz")));
    }
}
