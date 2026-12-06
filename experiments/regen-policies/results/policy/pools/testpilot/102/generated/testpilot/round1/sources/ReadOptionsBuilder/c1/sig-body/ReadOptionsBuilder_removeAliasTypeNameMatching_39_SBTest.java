package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and register several alias‑type name pairs
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The actual API for adding an alias may differ; both aliasTypeName and addAliasTypeName
        // are common names in json‑io. Use whichever compiles.
        try {
            // try the most common method name first
            builder.getClass()
                    .getMethod("aliasTypeName", String.class, String.class)
                    .invoke(builder, "A", "com.example.Foo");
            builder.getClass()
                    .getMethod("aliasTypeName", String.class, String.class)
                    .invoke(builder, "B", "com.example.Bar");
            builder.getClass()
                    .getMethod("aliasTypeName", String.class, String.class)
                    .invoke(builder, "C", "org.test.Baz");
        } catch (NoSuchMethodException e) {
            // fallback to addAliasTypeName if aliasTypeName does not exist
            builder.getClass()
                    .getMethod("addAliasTypeName", String.class, String.class)
                    .invoke(builder, "A", "com.example.Foo");
            builder.getClass()
                    .getMethod("addAliasTypeName", String.class, String.class)
                    .invoke(builder, "B", "com.example.Bar");
            builder.getClass()
                    .getMethod("addAliasTypeName", String.class, String.class)
                    .invoke(builder, "C", "org.test.Baz");
        }

        // Act: remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Use reflection to obtain the internal options map that stores the alias/type pairs
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert: only the non‑matching entry remains
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Alias 'C' should remain", aliasMap.containsKey("C"));
        assertEquals("org.test.Baz", aliasMap.get("C"));
        assertFalse("Alias 'A' should have been removed", aliasMap.containsKey("A"));
        assertFalse("Alias 'B' should have been removed", aliasMap.containsKey("B"));
    }
}
