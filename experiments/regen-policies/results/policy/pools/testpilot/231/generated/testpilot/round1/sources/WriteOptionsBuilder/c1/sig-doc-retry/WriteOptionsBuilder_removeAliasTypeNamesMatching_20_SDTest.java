package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Create a builder and add a couple of aliases that map to fully‑qualified class names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The current WriteOptionsBuilder API expects the fully‑qualified class name as a String
        builder.addAlias("list", java.util.ArrayList.class.getName());
        builder.addAlias("map", java.util.HashMap.class.getName());

        // Verify that both aliases are present
        Map<String, String> aliasMap = getAliasMap(builder);
        assertEquals("Expected two aliases before removal", 2, aliasMap.size());
        assertTrue(aliasMap.containsKey("list"));
        assertTrue(aliasMap.containsKey("map"));

        // Remove aliases whose fully‑qualified class name ends with "ArrayList"
        builder.removeAliasTypeNamesMatching("*ArrayList");

        // The "list" alias should be gone, "map" should remain
        aliasMap = getAliasMap(builder);
        assertFalse("Alias 'list' should have been removed", aliasMap.containsKey("list"));
        assertTrue("Alias 'map' should still be present", aliasMap.containsKey("map"));
        assertEquals("Only one alias should remain", 1, aliasMap.size());

        // Now remove aliases using a pattern with a single‑character wildcard
        builder.removeAliasTypeNamesMatching("?ava.util.HashMap");

        // The "map" alias should now be removed as well
        aliasMap = getAliasMap(builder);
        assertFalse("Alias 'map' should have been removed", aliasMap.containsKey("map"));
        assertEquals("No aliases should remain", 0, aliasMap.size());
    }

    /**
     * Helper that uses reflection to obtain the internal alias map from a WriteOptionsBuilder.
     * The map is of type Map<String,String> where the key is the alias and the value is the
     * fully‑qualified class name.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(WriteOptionsBuilder builder) throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("aliases");
        f.setAccessible(true);
        return (Map<String, String>) f.get(builder);
    }
}
