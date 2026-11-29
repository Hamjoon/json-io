package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    // Dummy class used for alias registration
    public static class DummyClass {}

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the internal permanent‑alias map via reflection.
        //    The map lives in JsonWriter, not directly in WriteOptionsBuilder.
        // -----------------------------------------------------------------
        Field mapField = JsonWriter.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean start – remove any leftover entries that might interfere
        aliasMap.clear();

        // -----------------------------------------------------------------
        // 2. Register a permanent alias for the DummyClass.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "MyDummyAlias");

        // Verify that the alias was indeed added
        assertTrue("Alias map should contain the DummyClass entry after registration",
                aliasMap.containsKey(DummyClass.class.getName()));
        assertEquals("Alias value should match the one supplied",
                "MyDummyAlias", aliasMap.get(DummyClass.class.getName()));

        // -----------------------------------------------------------------
        // 3. Remove aliases whose class name matches a pattern.
        //    The pattern ".*DummyClass" should match the fully‑qualified name
        //    of DummyClass (e.g., "com.cedarsoftware.io.WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest$DummyClass").
        // -----------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(".*DummyClass");

        // -----------------------------------------------------------------
        // 4. Assert that the entry has been removed.
        // -----------------------------------------------------------------
        assertFalse("Alias map should no longer contain the DummyClass entry after removal",
                aliasMap.containsKey(DummyClass.class.getName()));
    }
}
