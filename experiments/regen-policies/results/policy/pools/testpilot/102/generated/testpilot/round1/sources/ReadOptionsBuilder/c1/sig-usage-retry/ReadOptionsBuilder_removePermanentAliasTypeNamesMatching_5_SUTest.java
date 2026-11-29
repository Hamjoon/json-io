package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static map that holds permanent alias type names
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Directly add two permanent aliases: one that matches the pattern, one that does not
        aliasMap.put("AliasMatch", "com.example.Foo");
        aliasMap.put("AliasNoMatch", "org.other.Bar");

        // Verify both entries are present before removal
        assertTrue(aliasMap.containsKey("AliasMatch"));
        assertTrue(aliasMap.containsKey("AliasNoMatch"));

        // Invoke the method under test with a pattern that matches only the first entry
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // The matching entry should have been removed
        assertFalse("Alias matching the pattern should be removed", aliasMap.containsKey("AliasMatch"));
        // The non‑matching entry should remain untouched
        assertTrue("Alias not matching the pattern should remain", aliasMap.containsKey("AliasNoMatch"));
    }
}
