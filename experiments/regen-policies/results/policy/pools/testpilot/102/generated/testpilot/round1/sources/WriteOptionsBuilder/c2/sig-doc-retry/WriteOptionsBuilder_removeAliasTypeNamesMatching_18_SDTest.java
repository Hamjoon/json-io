package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and add a few type aliases using the public API
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAlias(String.class, "StrAlias");
        builder.addAlias(Integer.class, "IntAlias");
        builder.addAlias(java.util.ArrayList.class, "ListAlias");

        // Act – remove aliases whose fully‑qualified type name starts with "java.lang.S"
        builder.removeAliasTypeNamesMatching("java.lang.S*");

        // Use reflection to obtain the internal alias map (named "typeAliases" in the source)
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(builder);

        // Assert – the matching entry has been removed, others remain
        assertFalse("Alias for java.lang.String should have been removed",
                aliasMap.containsKey("java.lang.String"));
        assertTrue("Alias for java.lang.Integer should remain",
                aliasMap.containsKey("java.lang.Integer"));
        assertTrue("Alias for java.util.ArrayList should remain",
                aliasMap.containsKey("java.util.ArrayList"));
    }
}
