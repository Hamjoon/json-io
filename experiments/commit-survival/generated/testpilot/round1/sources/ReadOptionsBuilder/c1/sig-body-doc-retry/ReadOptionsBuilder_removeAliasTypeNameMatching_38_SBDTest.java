package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register several alias → type mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The correct overload is aliasTypeName(Class<?>, String)
        builder.aliasTypeName(java.util.ArrayList.class, "listAlias");
        builder.aliasTypeName(java.util.HashMap.class, "mapAlias");
        builder.aliasTypeName(java.lang.String.class, "stringAlias");
        builder.aliasTypeName(java.lang.Integer.class, "intAlias");

        // Verify the initial state contains all four entries
        Map<String, String> before = getAliasMap(builder);
        assertEquals(4, before.size());
        assertTrue(before.containsKey("listAlias"));
        assertTrue(before.containsKey("mapAlias"));
        assertTrue(before.containsKey("stringAlias"));
        assertTrue(before.containsKey("intAlias"));

        // Act – remove all aliases whose fully‑qualified type name matches the pattern "java.util.*"
        builder.removeAliasTypeNameMatching("java.util.*");

        // Assert – only the non‑matching entries remain
        Map<String, String> after = getAliasMap(builder);
        assertEquals(2, after.size());
        assertTrue("String alias should remain", after.containsKey("stringAlias"));
        assertTrue("Integer alias should remain", after.containsKey("intAlias"));
        assertFalse("ArrayList alias should have been removed", after.containsKey("listAlias"));
        assertFalse("HashMap alias should have been removed", after.containsKey("mapAlias"));
    }

    /**
     * Uses reflection to obtain the internal alias map from a ReadOptionsBuilder instance.
     *
     * @param builder the builder whose alias map is required
     * @return the alias map (alias → fully qualified class name)
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder holds a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a field named "aliasTypeNames"
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        return (Map<String, String>) aliasField.get(options);
    }
}
