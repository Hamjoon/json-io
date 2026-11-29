package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register a few type aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The WriteOptionsBuilder API expects a Class object for the type to be aliased.
        builder.addAlias(ArrayList.class, "A");
        builder.addAlias(HashMap.class, "H");
        builder.addAlias(String.class, "S");

        // Act – remove all aliases whose fully‑qualified class name matches the pattern
        builder.removeAliasTypeNamesMatching("java.util.*");

        // Assert – use reflection to inspect the internal alias map
        Field mapField;
        try {
            // In json‑io the field is called "typeAliases"
            mapField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            // Fallback to older name "aliases" if the implementation changed
            mapField = WriteOptionsBuilder.class.getDeclaredField("aliases");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // The two java.util entries must have been removed
        assertFalse("Alias for java.util.ArrayList should be removed",
                aliasMap.containsKey(ArrayList.class.getName()));
        assertFalse("Alias for java.util.HashMap should be removed",
                aliasMap.containsKey(HashMap.class.getName()));

        // The java.lang entry must remain untouched
        assertTrue("Alias for java.lang.String should remain",
                aliasMap.containsKey(String.class.getName()));
        assertEquals("S", aliasMap.get(String.class.getName()));
    }
}
