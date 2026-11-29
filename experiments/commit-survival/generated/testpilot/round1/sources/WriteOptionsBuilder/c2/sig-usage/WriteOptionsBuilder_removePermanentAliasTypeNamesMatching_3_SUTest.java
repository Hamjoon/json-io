package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal map that stores permanent alias type names.
        // The field name in json‑io is PERMANENT_ALIAS_TYPE_NAMES.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test.
        aliasMap.clear();

        // Add two permanent aliases: one that should match the pattern, one that should not.
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("org.other.Bar", "BarAlias");

        // Verify both entries are present.
        assertTrue("Alias map should contain com.example.Foo before removal",
                aliasMap.containsKey("com.example.Foo"));
        assertTrue("Alias map should contain org.other.Bar before removal",
                aliasMap.containsKey("org.other.Bar"));

        // Remove aliases that match the pattern "com.example.*"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // The matching entry must be removed.
        assertFalse("Alias map should no longer contain com.example.Foo after removal",
                aliasMap.containsKey("com.example.Foo"));

        // The non‑matching entry must remain untouched.
        assertTrue("Alias map should still contain org.other.Bar after removal",
                aliasMap.containsKey("org.other.Bar"));
        assertEquals("BarAlias", aliasMap.get("org.other.Bar"));
    }
}
