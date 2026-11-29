package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Build a ReadOptionsBuilder with several alias entries
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .alias("list", java.util.ArrayList.class)      // java.util.ArrayList
                .alias("map", java.util.HashMap.class)        // java.util.HashMap
                .alias("string", java.lang.String.class)      // java.lang.String
                .alias("linked", java.util.LinkedList.class); // java.util.LinkedList

        // Remove all aliases whose fully‑qualified class name ends with "List"
        builder.removeAliasTypeNameMatching("*List");

        // Access the internal alias map via reflection (field name in json‑io is "typeAliases")
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) getPrivateField(builder, "typeAliases");

        // The aliases for ArrayList and LinkedList should have been removed
        assertFalse("Alias for ArrayList should be removed", aliasMap.containsKey("list"));
        assertFalse("Alias for LinkedList should be removed", aliasMap.containsKey("linked"));

        // The aliases for HashMap and String should remain
        assertTrue("Alias for HashMap should remain", aliasMap.containsKey("map"));
        assertEquals(java.util.HashMap.class, aliasMap.get("map"));
        assertTrue("Alias for String should remain", aliasMap.containsKey("string"));
        assertEquals(java.lang.String.class, aliasMap.get("string"));

        // Additional pattern test: remove alias whose class name matches "java.lang.Str?ng"
        builder.removeAliasTypeNameMatching("java.lang.Str?ng");
        aliasMap = (Map<String, Class<?>>) getPrivateField(builder, "typeAliases");
        assertFalse("Alias for String should be removed by second pattern", aliasMap.containsKey("string"));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
