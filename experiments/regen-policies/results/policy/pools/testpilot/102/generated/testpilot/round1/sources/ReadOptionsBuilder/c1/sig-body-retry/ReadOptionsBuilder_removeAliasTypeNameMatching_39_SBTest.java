package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a builder and register several alias‑type name pairs
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The json‑io API historically exposed the method as either
        //   aliasTypeName(String alias, String typeName)
        // or
        //   addAliasTypeName(String alias, String typeName)
        // Use reflection to call whichever is present.
        Method aliasMethod;
        try {
            aliasMethod = builder.getClass()
                    .getMethod("aliasTypeName", String.class, String.class);
        } catch (NoSuchMethodException e) {
            aliasMethod = builder.getClass()
                    .getMethod("addAliasTypeName", String.class, String.class);
        }

        aliasMethod.invoke(builder, "A", "com.example.Foo");
        aliasMethod.invoke(builder, "B", "com.example.Bar");
        aliasMethod.invoke(builder, "C", "org.test.Baz");

        // ------------------------------------------------------------
        // Act – remove all alias entries whose type name matches the wildcard pattern
        // ------------------------------------------------------------
        builder.removeAliasTypeNameMatching("com.example.*");

        // ------------------------------------------------------------
        // Assert – obtain the internal alias map and verify its contents
        // ------------------------------------------------------------
        // The builder stores all options in a private field called "options"
        // (type Map<String,Object>).  The alias map itself is stored under the
        // key "aliasTypeNames" inside that map.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> options = (Map<String, Object>) optionsField.get(builder);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) options.get("aliasTypeNames");

        // Verify that only the non‑matching entry remains
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Alias 'C' should remain", aliasMap.containsKey("C"));
        assertEquals("org.test.Baz", aliasMap.get("C"));
        assertFalse("Alias 'A' should have been removed", aliasMap.containsKey("A"));
        assertFalse("Alias 'B' should have been removed", aliasMap.containsKey("B"));
    }
}
