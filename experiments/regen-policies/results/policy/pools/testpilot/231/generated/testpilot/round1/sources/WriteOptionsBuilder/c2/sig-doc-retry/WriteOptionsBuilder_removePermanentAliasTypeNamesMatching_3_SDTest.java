package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    // Simple dummy class used only for alias registration
    public static class Dummy {
        public int value = 42;
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a permanent alias for the Dummy class using the builder.
        // -----------------------------------------------------------------
        // The correct overload takes a Class object, not a String.
        WriteOptionsBuilder.withAlias(Dummy.class, "DUMMY_ALIAS");

        // -----------------------------------------------------------------
        // 2. Obtain the internal permanent‑alias map via reflection.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // 3. Verify that the alias was indeed added.
        // -----------------------------------------------------------------
        assertTrue("Alias map should contain the Dummy class before removal",
                aliasMap.containsKey(Dummy.class.getName()));
        assertEquals("Alias value should match what was registered",
                "DUMMY_ALIAS", aliasMap.get(Dummy.class.getName()));

        // -----------------------------------------------------------------
        // 4. Call the method under test with a pattern that matches the class name.
        // -----------------------------------------------------------------
        // removePermanentAliasTypeNamesMatching expects a regular‑expression pattern.
        // Using ".*<full‑class‑name>.*" guarantees a match.
        String pattern = ".*" + Dummy.class.getName() + ".*";
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);

        // -----------------------------------------------------------------
        // 5. Verify that the entry has been removed from the map.
        // -----------------------------------------------------------------
        assertFalse("Alias map should no longer contain the Dummy class after removal",
                aliasMap.containsKey(Dummy.class.getName()));

        // -----------------------------------------------------------------
        // 6. Clean‑up: ensure the map is empty for other tests.
        // -----------------------------------------------------------------
        aliasMap.clear();
    }
}
