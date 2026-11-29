package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() {
        // Arrange: create a builder and register several aliases with fully‑qualified class names
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("list", java.util.ArrayList.class.getName());
        builder.addAlias("map", java.util.HashMap.class.getName());
        builder.addAlias("str", java.lang.String.class.getName());
        builder.addAlias("date", java.util.Date.class.getName());
        builder.addAlias("int", java.lang.Integer.class.getName());

        // Act: remove all aliases whose target class name matches the pattern "java.util.*"
        builder.removeAliasTypeNameMatching("java.util.*");

        // Build the ReadOptions to retrieve the resulting alias map
        ReadOptions options = builder.build();
        Map<String, String> aliases = options.getAliases();   // Map<alias, fullyQualifiedClassName>

        // Expected remaining aliases: "str" -> "java.lang.String", "int" -> "java.lang.Integer"
        assertEquals("Exactly two aliases should remain after removal", 2, aliases.size());
        assertTrue("Alias for String should remain", aliases.containsKey("str"));
        assertEquals("java.lang.String", aliases.get("str"));
        assertTrue("Alias for Integer should remain", aliases.containsKey("int"));
        assertEquals("java.lang.Integer", aliases.get("int"));

        // Ensure that the removed aliases are indeed gone
        assertFalse("Alias for ArrayList should have been removed", aliases.containsKey("list"));
        assertFalse("Alias for HashMap should have been removed", aliases.containsKey("map"));
        assertFalse("Alias for Date should have been removed", aliases.containsKey("date"));
    }
}
