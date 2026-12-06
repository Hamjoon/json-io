package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add a couple of aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("listAlias", java.util.ArrayList.class);
        builder.addAlias("mapAlias", java.util.HashMap.class);
        builder.addAlias("setAlias", java.util.HashSet.class);

        // Act: remove all aliases whose fully‑qualified type name matches the pattern
        // The pattern "java.util.A*List" should match java.util.ArrayList but not HashMap or HashSet
        builder.removeAliasTypeNameMatching("java.util.A*List");

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal alias map (the field name in ReadOptions is "aliases")
        Field aliasField = options.getClass().getDeclaredField("aliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(options);

        // Assert: the alias for ArrayList has been removed, the others remain
        assertEquals("Exactly two aliases should remain after removal", 2, aliasMap.size());
        assertFalse("Alias for ArrayList should have been removed", aliasMap.containsKey("listAlias"));
        assertTrue("Alias for HashMap should still be present", aliasMap.containsKey("mapAlias"));
        assertTrue("Alias for HashSet should still be present", aliasMap.containsKey("setAlias"));
        assertEquals(java.util.HashMap.class, aliasMap.get("mapAlias"));
        assertEquals(java.util.HashSet.class, aliasMap.get("setAlias"));
    }
}
