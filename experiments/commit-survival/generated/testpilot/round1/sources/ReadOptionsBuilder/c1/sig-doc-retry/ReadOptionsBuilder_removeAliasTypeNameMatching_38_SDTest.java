package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Directly populate the internal alias map (the builder does not expose a public alias method in this version)
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) getPrivateField(builder, "typeAliases");
        if (aliasMap == null) {
            // If the field is not yet initialised, create one and inject it
            aliasMap = new HashMap<>();
            setPrivateField(builder, "typeAliases", aliasMap);
        }

        aliasMap.put("list", java.util.ArrayList.class);      // java.util.ArrayList
        aliasMap.put("map", java.util.HashMap.class);        // java.util.HashMap
        aliasMap.put("string", java.lang.String.class);      // java.lang.String
        aliasMap.put("linked", java.util.LinkedList.class);  // java.util.LinkedList

        // Remove all aliases whose fully‑qualified class name ends with "List"
        builder.removeAliasTypeNameMatching("*List");

        // Re‑obtain the map (the builder may have replaced it internally)
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> afterFirstRemoval = (Map<String, Class<?>>) getPrivateField(builder, "typeAliases");

        // The aliases for ArrayList and LinkedList should have been removed
        assertFalse("Alias for ArrayList should be removed", afterFirstRemoval.containsKey("list"));
        assertFalse("Alias for LinkedList should be removed", afterFirstRemoval.containsKey("linked"));

        // The aliases for HashMap and String should remain
        assertTrue("Alias for HashMap should remain", afterFirstRemoval.containsKey("map"));
        assertEquals(java.util.HashMap.class, afterFirstRemoval.get("map"));
        assertTrue("Alias for String should remain", afterFirstRemoval.containsKey("string"));
        assertEquals(java.lang.String.class, afterFirstRemoval.get("string"));

        // Additional pattern test: remove alias whose class name matches "java.lang.Str?ng"
        builder.removeAliasTypeNameMatching("java.lang.Str?ng");
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> afterSecondRemoval = (Map<String, Class<?>>) getPrivateField(builder, "typeAliases");
        assertFalse("Alias for String should be removed by second pattern", afterSecondRemoval.containsKey("string"));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Utility method to write a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
