package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static map that holds the permanent alias type names
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with two entries: one that should match the pattern and one that should not
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("org.other.Bar", "BarAlias");

        // Verify both entries are present
        assertEquals("Setup failed – expected 2 entries", 2, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("org.other.Bar"));

        // Invoke the method under test with a pattern that matches only the first entry
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Verify that the matching entry has been removed and the non‑matching entry remains
        assertEquals("After removal – expected 1 entry", 1, aliasMap.size());
        assertFalse("com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("org.other.Bar should remain", aliasMap.containsKey("org.other.Bar"));
    }
}
