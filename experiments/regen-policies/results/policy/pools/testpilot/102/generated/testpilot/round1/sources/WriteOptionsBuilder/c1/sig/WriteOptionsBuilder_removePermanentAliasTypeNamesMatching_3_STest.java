package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static map that holds the permanent alias type names
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Add two permanent aliases: one that will match the removal pattern, one that will not
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("org.other.Bar", "BarAlias");

        // Verify both entries are present
        assertTrue("Alias for com.example.Foo should be present", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Alias for org.other.Bar should be present", aliasMap.containsKey("org.other.Bar"));

        // Remove aliases whose class name matches the given regex pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

        // The matching entry should be removed
        assertFalse("Alias for com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        // The non‑matching entry should remain untouched
        assertTrue("Alias for org.other.Bar should remain", aliasMap.containsKey("org.other.Bar"));

        // Clean up after ourselves
        aliasMap.clear();
    }
}
